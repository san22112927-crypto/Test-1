package com.example.data.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.local.AppCustomizationDao
import com.example.data.local.AppCustomizationEntity
import com.example.data.preferences.SettingsRepository
import com.example.model.AppShortcutInfo
import com.example.model.InstalledApp
import com.example.model.WidgetShape
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

class InstalledAppsRepository(
  private val context: Context,
  private val customizationDao: AppCustomizationDao,
  private val settingsRepo: SettingsRepository? = null,
) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
  private val packageManager = context.packageManager

  private val rawAppsFlow = MutableStateFlow<List<RawAppRecord>>(emptyList())
  private val iconCache = object : LruCache<String, ImageBitmap>(256) {}
  private val _iconCacheVersion = MutableStateFlow(0)
  val iconCacheVersion: StateFlow<Int> = _iconCacheVersion.asStateFlow()

  private data class RawAppRecord(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean,
  ) {
    val key: String get() = "$packageName/$activityName"
  }

  private val hiddenKeysFlow: Flow<Set<String>> =
    settingsRepo?.hiddenAppKeysFlow ?: flowOf(emptySet())

  val appsFlow: Flow<List<InstalledApp>> =
    combine(rawAppsFlow, customizationDao.observeAll(), hiddenKeysFlow) { rawApps, customizations, hiddenSet ->
      val customMap = customizations.associateBy { it.appKey }
      var hasCustomLabels = false
      val mapped =
        rawApps.map { raw ->
          val custom = customMap[raw.key]
          if (!custom?.customLabel.isNullOrBlank()) hasCustomLabels = true
          InstalledApp(
            packageName = raw.packageName,
            activityName = raw.activityName,
            label = raw.label,
            customLabel = custom?.customLabel,
            isHidden = (raw.key in hiddenSet) || (custom?.isHidden == true),
            isLocked = custom?.isLocked ?: false,
            isZenRestricted = custom?.isZenRestricted ?: false,
            hideNotificationPreview = custom?.hideNotificationPreview,
            customIconKey = custom?.customIconKey,
            customIconUri = custom?.customIconUri,
            customIconShape = enumValues<WidgetShape>().firstOrNull { it.name == custom?.customIconShape },
            shortcuts = emptyList(),
            isSystemApp = raw.isSystemApp,
          )
        }
      if (hasCustomLabels) mapped.sortedBy { it.displayName.lowercase() } else mapped
    }

  init {
    registerPackageCallback()
    refreshApps()
    migrateLegacyHiddenAppsIfNeeded()
  }

  private fun migrateLegacyHiddenAppsIfNeeded() {
    val repo = settingsRepo ?: return
    scope.launch {
      if (repo.isHiddenMigratedFlow.first()) return@launch
      val legacyHiddenKeys =
        customizationDao.observeAll().first()
          .filter { it.isHidden }
          .map { it.appKey }
          .toSet()
      repo.migrateHiddenAppKeys(legacyHiddenKeys)
      legacyHiddenKeys.forEach { key ->
        val existing = customizationDao.getByKey(key)
        if (existing != null && existing.isHidden) {
          customizationDao.upsert(existing.copy(isHidden = false))
        }
      }
    }
  }

  fun refreshApps() {
    scope.launch {
      val loaded = queryInstalledApps()
      rawAppsFlow.value = loaded
      prewarmIcons(loaded)
    }
  }

  /**
   * Synchronous in-memory lookup so LazyColumn app rows render icons at 60 FPS with zero coroutine churn.
   */
  fun getCachedIcon(app: InstalledApp, globalPackPkg: String? = null): ImageBitmap? {
    val customKey = app.customIconKey
    if (customKey != null && customKey.startsWith("pack:")) {
      val packSpec = customKey.removePrefix("pack:")
      val packPkg = packSpec.substringBefore('/')
      val drawableName = packSpec.substringAfter('/', "")
      if (packPkg.isNotBlank() && drawableName.isNotBlank()) {
        val cacheKey = "pack_${packPkg}_$drawableName"
        iconCache.get(cacheKey)?.let { return it }
        IconPackHelper.loadIconPackBitmap(packageManager, packPkg, drawableName)?.let { bmp ->
          iconCache.put(cacheKey, bmp)
          return bmp
        }
      }
    }
    if (!globalPackPkg.isNullOrBlank()) {
      val cacheKey = "gpack_${globalPackPkg}_${app.key}"
      iconCache.get(cacheKey)?.let { return it }
      IconPackHelper.findMappedIconBitmap(packageManager, globalPackPkg, app.packageName, app.activityName)?.let { bmp ->
        iconCache.put(cacheKey, bmp)
        return bmp
      }
    }
    return iconCache.get(app.key)
  }

  private suspend fun prewarmIcons(apps: List<RawAppRecord>) {
    // Stage 1: warm top 24 visible apps immediately and bump UI once so first drawer open is instant.
    var firstBatch = 0
    for (record in apps.take(24)) {
      if (iconCache.get(record.key) == null) {
        loadIconSync(record.packageName, record.activityName)?.let { bmp ->
          iconCache.put(record.key, bmp)
          firstBatch++
        }
      }
    }
    if (firstBatch > 0) {
      _iconCacheVersion.value = _iconCacheVersion.value + 1
    }

    // Stage 2: warm remaining icons quietly in small batches with cooperative yields
    // so mid-range SoCs (e.g. Snapdragon 720G) keep smooth frame delivery.
    var tailBatch = 0
    for ((idx, record) in apps.drop(24).withIndex()) {
      if (iconCache.get(record.key) == null) {
        loadIconSync(record.packageName, record.activityName)?.let { bmp ->
          iconCache.put(record.key, bmp)
          tailBatch++
        }
      }
      if ((idx + 1) % 8 == 0) {
        if (tailBatch > 0) {
          _iconCacheVersion.value = _iconCacheVersion.value + 1
          tailBatch = 0
        }
        yield()
      }
    }
    if (tailBatch > 0) {
      _iconCacheVersion.value = _iconCacheVersion.value + 1
    }
  }

  private fun registerPackageCallback() {
    launcherApps?.registerCallback(
      object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
          if (packageName != null) {
            evictPackageIcons(packageName)
            cleanupRemovedPackage(packageName)
          }
          refreshApps()
        }

        override fun onPackageAdded(packageName: String?, user: UserHandle?) {
          refreshApps()
        }

        override fun onPackageChanged(packageName: String?, user: UserHandle?) {
          if (packageName != null) evictPackageIcons(packageName)
          refreshApps()
        }

        override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) {
          refreshApps()
        }

        override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) {
          refreshApps()
        }
      }
    )
  }

  private fun cleanupRemovedPackage(packageName: String) {
    scope.launch {
      settingsRepo?.removeHiddenKeysForPackage(packageName)
      runCatching {
        val current = customizationDao.observeAll().first()
        current.filter { it.packageName == packageName }.forEach {
          customizationDao.deleteByKey(it.appKey)
        }
      }
      runCatching {
        val safeName = packageName.replace('.', '_')
        context.filesDir
          .listFiles { f -> f.name.startsWith("icon_${safeName}") && f.name.endsWith(".png") }
          ?.forEach { it.delete() }
      }
    }
  }

  private fun evictPackageIcons(packageName: String) {
    val snapshot = iconCache.snapshot().keys.filter { it.startsWith("$packageName/") }
    snapshot.forEach { iconCache.remove(it) }
    if (snapshot.isNotEmpty()) {
      _iconCacheVersion.value = _iconCacheVersion.value + 1
    }
  }

  private fun queryInstalledApps(): List<RawAppRecord> {
    val ownPackage = context.packageName
    val results = mutableListOf<RawAppRecord>()
    val myUser = Process.myUserHandle()

    val activities =
      runCatching { launcherApps?.getActivityList(null, myUser).orEmpty() }.getOrDefault(emptyList())

    if (activities.isNotEmpty()) {
      for (info in activities) {
        val pkg = info.applicationInfo.packageName
        if (pkg == ownPackage) continue
        val act = info.componentName.className
        val label = info.label?.toString()?.takeIf { it.isNotBlank() } ?: pkg
        val isSys = (info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        results += RawAppRecord(pkg, act, label, isSys)
      }
    } else {
      val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
      val resolveInfos = packageManager.queryIntentActivities(intent, 0)
      for (ri in resolveInfos) {
        val pkg = ri.activityInfo?.packageName ?: continue
        if (pkg == ownPackage) continue
        val act = ri.activityInfo.name
        val label = ri.loadLabel(packageManager).toString().takeIf { it.isNotBlank() } ?: pkg
        val appFlags = ri.activityInfo.applicationInfo?.flags ?: 0
        val isSys = (appFlags and ApplicationInfo.FLAG_SYSTEM) != 0
        results += RawAppRecord(pkg, act, label, isSys)
      }
    }

    return results.distinctBy { it.key }.sortedBy { it.label.lowercase() }
  }

  /**
   * Loaded lazily only when a user long-presses a specific app so cold start never stalls on 100+ Binder calls.
   */
  suspend fun loadShortcutsForApp(packageName: String): List<AppShortcutInfo> =
    withContext(Dispatchers.IO) {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return@withContext emptyList()
      val la = launcherApps ?: return@withContext emptyList()
      if (!la.hasShortcutHostPermission()) return@withContext emptyList()
      runCatching {
        val query =
          LauncherApps.ShortcutQuery().apply {
            setPackage(packageName)
            setQueryFlags(
              LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
            )
          }
        la.getShortcuts(query, Process.myUserHandle())
          ?.take(5)
          ?.mapNotNull { info ->
            val short = info.shortLabel?.toString() ?: return@mapNotNull null
            AppShortcutInfo(
              id = info.id,
              shortLabel = short,
              longLabel = info.longLabel?.toString() ?: short,
              packageName = packageName,
            )
          }
          ?: emptyList()
      }.getOrDefault(emptyList())
    }

  private fun loadIconSync(packageName: String, activityName: String): ImageBitmap? {
    val drawable: Drawable? =
      runCatching {
        val component = ComponentName(packageName, activityName)
        packageManager.getActivityIcon(component)
      }.getOrElse {
        runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull()
      }

    return drawable?.toScaledBitmap(96)?.asImageBitmap()
  }

  fun launchApp(packageName: String, activityName: String): Boolean {
    val component = ComponentName(packageName, activityName)
    val launched =
      runCatching {
        if (launcherApps != null) {
          launcherApps.startMainActivity(component, Process.myUserHandle(), null, null)
          true
        } else {
          false
        }
      }.getOrDefault(false)

    val finalResult =
      if (launched) {
        true
      } else {
        runCatching {
          val intent =
            Intent(Intent.ACTION_MAIN).apply {
              addCategory(Intent.CATEGORY_LAUNCHER)
              setComponent(component)
              addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
          context.startActivity(intent)
          true
        }.getOrElse {
          runCatching {
            val fallback = packageManager.getLaunchIntentForPackage(packageName) ?: return@getOrElse false
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
            true
          }.getOrDefault(false)
        }
      }

    if (finalResult) {
      scope.launch {
        val key = "$packageName/$activityName"
        val existing = customizationDao.getByKey(key)
        customizationDao.upsert(
          (existing ?: AppCustomizationEntity(key, packageName, activityName)).copy(
            launchCount = (existing?.launchCount ?: 0) + 1,
            lastLaunchedAt = System.currentTimeMillis(),
          )
        )
      }
    }
    return finalResult
  }

  fun launchShortcut(shortcut: AppShortcutInfo): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return false
    val la = launcherApps ?: return false
    return runCatching {
      la.startShortcut(shortcut.packageName, shortcut.id, null, null, Process.myUserHandle())
      true
    }.getOrDefault(false)
  }

  fun openAppInfo(packageName: String) {
    runCatching {
      val intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", packageName, null)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }
  }

  fun buildUninstallIntent(packageName: String): Intent =
    Intent(Intent.ACTION_DELETE, Uri.fromParts("package", packageName, null)).apply {
      putExtra(Intent.EXTRA_RETURN_RESULT, true)
    }

  fun isPackageInstalled(packageName: String): Boolean =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
      } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0)
      }
      true
    }.getOrDefault(false)

  fun requestUninstall(packageName: String) {
    runCatching {
      val intent = buildUninstallIntent(packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(intent)
    }
  }

  suspend fun renameApp(app: InstalledApp, newLabel: String?) {
    updateCustomization(app) { it.copy(customLabel = newLabel?.trim()?.takeIf { s -> s.isNotEmpty() }) }
  }

  suspend fun setHidden(app: InstalledApp, hidden: Boolean) {
    if (settingsRepo != null) {
      settingsRepo.setAppHidden(app.key, hidden)
      val existing = customizationDao.getByKey(app.key)
      if (existing != null && existing.isHidden) {
        customizationDao.upsert(existing.copy(isHidden = false))
      }
    } else {
      updateCustomization(app) { it.copy(isHidden = hidden) }
    }
  }

  suspend fun setLocked(app: InstalledApp, locked: Boolean) {
    updateCustomization(app) { it.copy(isLocked = locked) }
  }

  suspend fun setZenRestricted(app: InstalledApp, restricted: Boolean) {
    updateCustomization(app) { it.copy(isZenRestricted = restricted) }
  }

  suspend fun setNotificationPreviewOverride(app: InstalledApp, hidePreview: Boolean?) {
    updateCustomization(app) { it.copy(hideNotificationPreview = hidePreview) }
  }

  suspend fun setCustomIcon(app: InstalledApp, iconKey: String?, iconUri: String?) {
    updateCustomization(app) { it.copy(customIconKey = iconKey, customIconUri = iconUri) }
    iconCache.remove(app.key)
    loadIconSync(app.packageName, app.activityName)?.let { bmp -> iconCache.put(app.key, bmp) }
    _iconCacheVersion.value = _iconCacheVersion.value + 1
  }

  suspend fun setCustomIconShape(app: InstalledApp, shape: WidgetShape?) {
    updateCustomization(app) { it.copy(customIconShape = shape?.name) }
    _iconCacheVersion.value = _iconCacheVersion.value + 1
  }

  private suspend fun updateCustomization(
    app: InstalledApp,
    transform: (AppCustomizationEntity) -> AppCustomizationEntity,
  ) {
    val current =
      customizationDao.getByKey(app.key)
        ?: AppCustomizationEntity(
          appKey = app.key,
          packageName = app.packageName,
          activityName = app.activityName,
        )
    customizationDao.upsert(transform(current))
  }

  private fun Drawable.toScaledBitmap(maxPx: Int): Bitmap {
    if (this is BitmapDrawable && bitmap != null && bitmap.width <= maxPx && bitmap.height <= maxPx) {
      return bitmap
    }
    val w = intrinsicWidth.takeIf { it > 0 } ?: maxPx
    val h = intrinsicHeight.takeIf { it > 0 } ?: maxPx
    val scale = minOf(maxPx.toFloat() / w, maxPx.toFloat() / h, 1f)
    val targetW = (w * scale).toInt().coerceAtLeast(1)
    val targetH = (h * scale).toInt().coerceAtLeast(1)
    val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bmp
  }
}
