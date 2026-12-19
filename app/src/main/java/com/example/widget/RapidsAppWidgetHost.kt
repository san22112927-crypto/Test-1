package com.example.widget

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import com.example.data.local.PlacedWidgetDao
import com.example.data.local.PlacedWidgetEntity
import com.example.model.PlacedWidget
import com.example.model.WidgetOrientation
import com.example.model.WidgetPlacementArea
import com.example.model.WidgetShape
import com.example.model.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class RapidsAppWidgetHost(
  private val context: Context,
  private val placedWidgetDao: PlacedWidgetDao,
) {
  companion object {
    const val HOST_ID = 1024
  }

  val appWidgetManager: AppWidgetManager? = AppWidgetManager.getInstance(context)
  val host: AppWidgetHost = AppWidgetHost(context, HOST_ID)
  private var listening = false

  val placedWidgetsFlow: Flow<List<PlacedWidget>> =
    placedWidgetDao.observeAll().map { list ->
      list.map { entity ->
        val area =
          enumValues<WidgetPlacementArea>().firstOrNull { it.name == entity.placementArea }
            ?: if (entity.showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET
        PlacedWidget(
          id = entity.id,
          appWidgetId = entity.appWidgetId,
          widgetType = enumValues<WidgetType>().firstOrNull { it.name == entity.widgetType }
            ?: WidgetType.ANDROID_APP_WIDGET,
          providerPackage = entity.providerPackage,
          providerClass = entity.providerClass,
          label = entity.label,
          xFraction = entity.xFraction,
          yFraction = entity.yFraction,
          widthFraction = entity.widthFraction,
          heightDp = entity.heightDp,
          alpha = entity.alpha,
          cornerRadiusDp = entity.cornerRadiusDp,
          showCardBackground = entity.showCardBackground,
          stackGroupId = entity.stackGroupId,
          stackOrder = entity.stackOrder,
          linkedFolderId = entity.linkedFolderId,
          page = entity.page.coerceIn(0, 4),
          columnSpan = entity.columnSpan.coerceIn(1, 3),
          showOnHome = area == WidgetPlacementArea.HOME_SCREEN,
          leftOrder = entity.leftOrder,
          widgetShape = enumValues<WidgetShape>().firstOrNull { it.name == entity.shapeStyle } ?: WidgetShape.ROUNDED,
          orientation = enumValues<WidgetOrientation>().firstOrNull { it.name == entity.orientation } ?: WidgetOrientation.HORIZONTAL,
          placementArea = area,
        )
      }.sortedWith(compareBy<PlacedWidget> { it.leftOrder }.thenBy { it.id })
    }

  val homeWidgetsFlow: Flow<List<PlacedWidget>> =
    placedWidgetsFlow.map { list -> list.filter { it.placementArea == WidgetPlacementArea.HOME_SCREEN } }

  val closetWidgetsFlow: Flow<List<PlacedWidget>> =
    placedWidgetsFlow.map { list -> list.filter { it.placementArea == WidgetPlacementArea.WIDGET_CLOSET } }

  fun ensureListening() {
    if (!listening) {
      runCatching {
        host.startListening()
        listening = true
      }
    }
  }

  fun stopListening() {
    if (listening) {
      runCatching {
        host.stopListening()
        listening = false
      }
    }
  }

  fun getInstalledProviders(): List<AppWidgetProviderInfo> {
    return runCatching {
      appWidgetManager?.installedProviders.orEmpty().sortedBy {
        it.loadLabel(context.packageManager)
      }
    }.getOrDefault(emptyList())
  }

  fun allocateWidgetId(): Int = host.allocateAppWidgetId()

  fun deleteAllocatedWidgetId(appWidgetId: Int) {
    if (appWidgetId >= 0) {
      runCatching { host.deleteAppWidgetId(appWidgetId) }
    }
  }

  fun tryBindWidget(appWidgetId: Int, info: AppWidgetProviderInfo): Boolean {
    val manager = appWidgetManager ?: return false
    return runCatching {
      manager.bindAppWidgetIdIfAllowed(appWidgetId, info.provider)
    }.getOrDefault(false)
  }

  fun createBindIntent(appWidgetId: Int, info: AppWidgetProviderInfo): Intent =
    Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
      putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
      putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
    }

  fun createConfigureIntentIfNeeded(info: AppWidgetProviderInfo, appWidgetId: Int): Intent? {
    val configure = info.configure ?: return null
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      val optional =
        (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) != 0
      val reconfigurable =
        (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE) != 0
      if (optional && reconfigurable) return null
    }
    return Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
      component = configure
      putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
    }
  }

  fun createHostView(appWidgetId: Int): AppWidgetHostView? {
    val manager = appWidgetManager ?: return null
    val info = manager.getAppWidgetInfo(appWidgetId) ?: return null
    return runCatching {
      ensureListening()
      host.createView(context, appWidgetId, info)
    }.getOrNull()
  }

  fun updateWidgetSize(hostView: AppWidgetHostView, widthDp: Float, heightDp: Float) {
    val w = widthDp.toInt().coerceAtLeast(60)
    val h = heightDp.toInt().coerceAtLeast(48)
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        hostView.updateAppWidgetSize(
          Bundle(),
          listOf(SizeF(w.toFloat(), h.toFloat())),
        )
      } else {
        @Suppress("DEPRECATION")
        hostView.updateAppWidgetSize(null, w, h, w, h)
      }
    }
  }

  suspend fun saveAndroidWidget(
    appWidgetId: Int,
    info: AppWidgetProviderInfo,
    stackGroupId: String? = null,
    page: Int = 0,
    showOnHome: Boolean = false,
    placementArea: WidgetPlacementArea =
      if (showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET,
  ) {
    val label = info.loadLabel(context.packageManager).ifBlank { info.provider.shortClassName }
    val defaultHeight =
      if (info.minHeight > 0) (info.minHeight / context.resources.displayMetrics.density).coerceIn(110f, 280f)
      else 156f
    val allExisting = placedWidgetDao.observeAll().firstOrNull().orEmpty()
    val areaExisting = allExisting.filter {
      val itemArea =
        enumValues<WidgetPlacementArea>().firstOrNull { a -> a.name == it.placementArea }
          ?: if (it.showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET
      itemArea == placementArea
    }
    val stackMember = stackGroupId?.let { gid -> areaExisting.firstOrNull { it.stackGroupId == gid } }
    val nextStackOrder = stackGroupId?.let { gid -> areaExisting.count { it.stackGroupId == gid } } ?: 0
    val isHome = placementArea == WidgetPlacementArea.HOME_SCREEN
    placedWidgetDao.insert(
      PlacedWidgetEntity(
        appWidgetId = appWidgetId,
        widgetType = WidgetType.ANDROID_APP_WIDGET.name,
        providerPackage = info.provider.packageName,
        providerClass = info.provider.className,
        label = label,
        xFraction = stackMember?.xFraction ?: 0.06f,
        yFraction = stackMember?.yFraction ?: 0.36f,
        widthFraction = stackMember?.widthFraction ?: 0.88f,
        heightDp = stackMember?.heightDp ?: defaultHeight,
        cornerRadiusDp = stackMember?.cornerRadiusDp ?: 20f,
        stackGroupId = stackGroupId,
        stackOrder = nextStackOrder,
        page = stackMember?.page ?: page.coerceIn(0, 4),
        columnSpan = stackMember?.columnSpan ?: 2,
        showOnHome = isHome,
        leftOrder = areaExisting.size,
        shapeStyle = stackMember?.shapeStyle ?: WidgetShape.ROUNDED.name,
        orientation = stackMember?.orientation ?: WidgetOrientation.HORIZONTAL.name,
        placementArea = placementArea.name,
      )
    )
  }

  suspend fun addBuiltInWidget(
    type: WidgetType,
    stackGroupId: String? = null,
    linkedFolderId: Long = 0L,
    customLabel: String? = null,
    page: Int = 0,
    columnSpan: Int? = null,
    showOnHome: Boolean = false,
    placementArea: WidgetPlacementArea =
      if (showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET,
  ) {
    val defaultH =
      when (type) {
        WidgetType.BUILTIN_CLOCK -> 118f
        WidgetType.BUILTIN_MUSIC -> 124f
        WidgetType.BUILTIN_CALENDAR -> 118f
        WidgetType.BUILTIN_NOTES -> 126f
        WidgetType.BUILTIN_SYSTEM_INFO -> 122f
        WidgetType.BUILTIN_WEATHER_ATMOS -> 118f
        WidgetType.BUILTIN_USAGE_BREAKER -> 132f
        WidgetType.BUILTIN_STEP_TIMER -> 132f
        WidgetType.BUILTIN_QUICK_TOGGLES -> 116f
        WidgetType.BUILTIN_QUOTES_MANTRA -> 118f
        WidgetType.BUILTIN_APP_FOLDER -> 168f
        WidgetType.ANDROID_APP_WIDGET -> 156f
      }
    val defaultSpan =
      columnSpan
        ?: when (type) {
          WidgetType.BUILTIN_APP_FOLDER,
          WidgetType.BUILTIN_QUICK_TOGGLES,
          WidgetType.BUILTIN_USAGE_BREAKER,
          WidgetType.ANDROID_APP_WIDGET -> 2
          else -> 1
        }
    val allExisting = placedWidgetDao.observeAll().firstOrNull().orEmpty()
    val areaExisting = allExisting.filter {
      val itemArea =
        enumValues<WidgetPlacementArea>().firstOrNull { a -> a.name == it.placementArea }
          ?: if (it.showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET
      itemArea == placementArea
    }
    val stackMember = stackGroupId?.let { gid -> areaExisting.firstOrNull { it.stackGroupId == gid } }
    val nextOrder = stackGroupId?.let { gid -> areaExisting.count { it.stackGroupId == gid } } ?: 0
    val isHome = placementArea == WidgetPlacementArea.HOME_SCREEN

    placedWidgetDao.insert(
      PlacedWidgetEntity(
        appWidgetId = -1,
        widgetType = type.name,
        label = customLabel ?: type.displayName,
        xFraction = stackMember?.xFraction ?: 0.06f,
        yFraction = stackMember?.yFraction ?: 0.36f,
        widthFraction = stackMember?.widthFraction ?: 0.88f,
        heightDp = stackMember?.heightDp ?: defaultH,
        cornerRadiusDp = stackMember?.cornerRadiusDp ?: 20f,
        stackGroupId = stackGroupId,
        stackOrder = nextOrder,
        linkedFolderId = linkedFolderId,
        page = stackMember?.page ?: page.coerceIn(0, 4),
        columnSpan = stackMember?.columnSpan ?: defaultSpan.coerceIn(1, 3),
        showOnHome = isHome,
        leftOrder = areaExisting.size,
        shapeStyle = stackMember?.shapeStyle ?: WidgetShape.ROUNDED.name,
        orientation = stackMember?.orientation ?: WidgetOrientation.HORIZONTAL.name,
        placementArea = placementArea.name,
      )
    )
  }

  suspend fun duplicateWidgetToArea(widget: PlacedWidget, targetArea: WidgetPlacementArea): Boolean {
    if (widget.placementArea == targetArea) return false
    val allExisting = placedWidgetDao.observeAll().firstOrNull().orEmpty()
    val areaExisting = allExisting.filter {
      val itemArea =
        enumValues<WidgetPlacementArea>().firstOrNull { a -> a.name == it.placementArea }
          ?: if (it.showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET
      itemArea == targetArea
    }
    val isHome = targetArea == WidgetPlacementArea.HOME_SCREEN
    if (widget.widgetType == WidgetType.ANDROID_APP_WIDGET) {
      // Android OS binds an appWidgetId to a single host instance; attempt automatic bind for a fresh independent ID.
      val info = appWidgetManager?.installedProviders?.firstOrNull {
        it.provider.packageName == widget.providerPackage && it.provider.className == widget.providerClass
      } ?: return false
      val newId = allocateWidgetId()
      val bound = tryBindWidget(newId, info)
      if (!bound) {
        deleteAllocatedWidgetId(newId)
        return false
      }
      placedWidgetDao.insert(
        PlacedWidgetEntity(
          appWidgetId = newId,
          widgetType = WidgetType.ANDROID_APP_WIDGET.name,
          providerPackage = widget.providerPackage,
          providerClass = widget.providerClass,
          label = widget.label,
          xFraction = 0.06f,
          yFraction = 0.36f,
          widthFraction = widget.widthFraction.coerceIn(0.28f, 0.96f),
          heightDp = widget.heightDp.coerceIn(68f, 420f),
          alpha = widget.alpha,
          cornerRadiusDp = widget.cornerRadiusDp,
          showCardBackground = widget.showCardBackground,
          stackGroupId = null,
          stackOrder = 0,
          linkedFolderId = 0L,
          page = 0,
          columnSpan = widget.columnSpan,
          showOnHome = isHome,
          leftOrder = areaExisting.size,
          shapeStyle = widget.widgetShape.name,
          orientation = widget.orientation.name,
          placementArea = targetArea.name,
        )
      )
      return true
    }

    placedWidgetDao.insert(
      PlacedWidgetEntity(
        appWidgetId = -1,
        widgetType = widget.widgetType.name,
        providerPackage = widget.providerPackage,
        providerClass = widget.providerClass,
        label = widget.label,
        xFraction = widget.xFraction,
        yFraction = widget.yFraction,
        widthFraction = widget.widthFraction,
        heightDp = widget.heightDp,
        alpha = widget.alpha,
        cornerRadiusDp = widget.cornerRadiusDp,
        showCardBackground = widget.showCardBackground,
        stackGroupId = null,
        stackOrder = 0,
        linkedFolderId = widget.linkedFolderId,
        page = 0,
        columnSpan = widget.columnSpan,
        showOnHome = isHome,
        leftOrder = areaExisting.size,
        shapeStyle = widget.widgetShape.name,
        orientation = widget.orientation.name,
        placementArea = targetArea.name,
      )
    )
    return true
  }

  suspend fun seedDefaultLeftPanelWidgetsIfNeeded() {
    // Left widget deck intentionally starts clean with no pre-seeded built-in widgets.
    // Users can add any Android AppWidget, built-in live tile, or app folder via the + Add button.
  }

  suspend fun swapWidgetOrder(a: PlacedWidget, b: PlacedWidget) {
    val orderA = a.leftOrder
    val orderB = if (b.leftOrder == a.leftOrder) a.leftOrder + 1 else b.leftOrder
    updateWidgetLayout(a.copy(leftOrder = orderB))
    updateWidgetLayout(b.copy(leftOrder = orderA))
  }

  suspend fun stackWidgetWithTarget(source: PlacedWidget, target: PlacedWidget) {
    if (source.placementArea != target.placementArea) return
    val groupId = target.stackGroupId ?: "stack_${target.id}"
    val existing = placedWidgetDao.observeAll().firstOrNull().orEmpty()
    if (target.stackGroupId == null) {
      updateWidgetLayout(target.copy(stackGroupId = groupId, stackOrder = 0))
    }
    val nextOrder = existing.count {
      val itemArea =
        enumValues<WidgetPlacementArea>().firstOrNull { a -> a.name == it.placementArea }
          ?: if (it.showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET
      it.stackGroupId == groupId && itemArea == target.placementArea
    }
    updateWidgetLayout(
      source.copy(
        xFraction = target.xFraction,
        yFraction = target.yFraction,
        widthFraction = target.widthFraction,
        heightDp = maxOf(source.heightDp, target.heightDp),
        cornerRadiusDp = target.cornerRadiusDp,
        stackGroupId = groupId,
        stackOrder = nextOrder,
        page = target.page,
        columnSpan = target.columnSpan,
        showOnHome = target.placementArea == WidgetPlacementArea.HOME_SCREEN,
        widgetShape = target.widgetShape,
        orientation = target.orientation,
        placementArea = target.placementArea,
      )
    )
  }

  suspend fun unstackWidget(widget: PlacedWidget) {
    updateWidgetLayout(
      widget.copy(
        stackGroupId = null,
        stackOrder = 0,
        yFraction = (widget.yFraction + 0.16f).coerceIn(0.10f, 0.78f),
      )
    )
  }

  suspend fun updateWidgetLayout(widget: PlacedWidget) {
    val resolvedArea =
      if (widget.placementArea == WidgetPlacementArea.HOME_SCREEN || widget.showOnHome) {
        if (widget.placementArea != WidgetPlacementArea.WIDGET_CLOSET) WidgetPlacementArea.HOME_SCREEN
        else widget.placementArea
      } else {
        widget.placementArea
      }
    placedWidgetDao.upsert(
      PlacedWidgetEntity(
        id = widget.id,
        appWidgetId = widget.appWidgetId,
        widgetType = widget.widgetType.name,
        providerPackage = widget.providerPackage,
        providerClass = widget.providerClass,
        label = widget.label,
        xFraction = widget.xFraction.coerceIn(0f, 0.82f),
        yFraction = widget.yFraction.coerceIn(0.06f, 0.84f),
        widthFraction = widget.widthFraction.coerceIn(0.28f, 0.96f),
        heightDp = widget.heightDp.coerceIn(68f, 420f),
        alpha = widget.alpha.coerceIn(0.2f, 1f),
        cornerRadiusDp = widget.cornerRadiusDp.coerceIn(0f, 36f),
        showCardBackground = widget.showCardBackground,
        stackGroupId = widget.stackGroupId,
        stackOrder = widget.stackOrder,
        linkedFolderId = widget.linkedFolderId,
        page = widget.page.coerceIn(0, 4),
        columnSpan = widget.columnSpan.coerceIn(1, 3),
        showOnHome = resolvedArea == WidgetPlacementArea.HOME_SCREEN,
        leftOrder = widget.leftOrder,
        shapeStyle = widget.widgetShape.name,
        orientation = widget.orientation.name,
        placementArea = resolvedArea.name,
      )
    )
  }

  suspend fun removeWidget(widget: PlacedWidget) {
    placedWidgetDao.deleteById(widget.id)
    if (widget.appWidgetId >= 0) {
      deleteAllocatedWidgetId(widget.appWidgetId)
    }
  }
}
