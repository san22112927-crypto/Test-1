package com.example.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.res.ResourcesCompat
import java.util.concurrent.ConcurrentHashMap
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

data class InstalledIconPack(
  val packageName: String,
  val label: String,
)

data class IconPackEntry(
  val drawableName: String,
  val displayLabel: String,
)

object IconPackHelper {
  private val THEME_ACTIONS = listOf(
    "org.adw.launcher.THEMES",
    "com.novalauncher.THEME",
    "com.anddoes.launcher.THEME",
    "com.gau.go.launcherex.theme",
  )

  private val appFilterCache = ConcurrentHashMap<String, Map<String, String>>()
  private val drawableListCache = ConcurrentHashMap<String, List<IconPackEntry>>()

  fun getInstalledIconPacks(pm: PackageManager): List<InstalledIconPack> {
    val found = LinkedHashMap<String, InstalledIconPack>()
    for (action in THEME_ACTIONS) {
      val intent = Intent(action)
      val list = runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
      for (ri in list) {
        val pkg = ri.activityInfo?.packageName ?: continue
        if (!found.containsKey(pkg)) {
          val label = ri.loadLabel(pm).toString().ifBlank { pkg }
          found[pkg] = InstalledIconPack(packageName = pkg, label = label)
        }
      }
    }
    return found.values.sortedBy { it.label.lowercase() }
  }

  fun findMappedIconBitmap(
    pm: PackageManager,
    packPkg: String,
    appPackage: String,
    appActivity: String,
    maxPx: Int = 96,
  ): ImageBitmap? {
    val map = getOrLoadAppFilter(pm, packPkg)
    val componentKey = "ComponentInfo{$appPackage/$appActivity}".lowercase()
    val pkgKey = "$appPackage/".lowercase()
    val drawableName =
      map[componentKey]
        ?: map.entries.firstOrNull { it.key.contains(pkgKey) }?.value
        ?: return null
    return loadIconPackBitmap(pm, packPkg, drawableName, maxPx)
  }

  fun loadIconPackBitmap(
    pm: PackageManager,
    packPkg: String,
    drawableName: String,
    maxPx: Int = 96,
  ): ImageBitmap? {
    return runCatching {
      val res = pm.getResourcesForApplication(packPkg)
      val id = res.getIdentifier(drawableName, "drawable", packPkg)
      if (id == 0) return null
      val drawable = ResourcesCompat.getDrawable(res, id, null) ?: return null
      drawable.toIconBitmap(maxPx)
    }.getOrNull()
  }

  fun listPackIcons(pm: PackageManager, packPkg: String, limit: Int = 180): List<IconPackEntry> {
    drawableListCache[packPkg]?.let { return it }
    val entries = linkedMapOf<String, IconPackEntry>()
    runCatching {
      val res = pm.getResourcesForApplication(packPkg)
      val xmlId = res.getIdentifier("drawable", "xml", packPkg)
      if (xmlId != 0) {
        res.getXml(xmlId).use { parser ->
          parseDrawableEntries(parser, entries, limit)
        }
      } else {
        res.assets.open("drawable.xml").use { input ->
          val factory = XmlPullParserFactory.newInstance()
          val parser = factory.newPullParser()
          parser.setInput(input, "UTF-8")
          parseDrawableEntries(parser, entries, limit)
        }
      }
    }
    if (entries.isEmpty()) {
      getOrLoadAppFilter(pm, packPkg).values.distinct().take(limit).forEach { name ->
        entries[name] = IconPackEntry(name, name.replace('_', ' '))
      }
    }
    val list = entries.values.take(limit)
    drawableListCache[packPkg] = list
    return list
  }

  fun openPlayStoreIconPackSearch(context: Context) {
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=icon+pack")).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/search?q=icon+pack&c=apps")).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(marketIntent) }
      .onFailure { runCatching { context.startActivity(webIntent) } }
  }

  private fun parseDrawableEntries(
    parser: XmlPullParser,
    out: LinkedHashMap<String, IconPackEntry>,
    limit: Int,
  ) {
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT && out.size < limit) {
      if (event == XmlPullParser.START_TAG && parser.name == "item") {
        val drawable = parser.getAttributeValue(null, "drawable")?.trim()
        if (!drawable.isNullOrBlank()) {
          out.putIfAbsent(drawable, IconPackEntry(drawable, drawable.replace('_', ' ')))
        }
      }
      event = parser.next()
    }
  }

  private fun getOrLoadAppFilter(pm: PackageManager, packPkg: String): Map<String, String> {
    appFilterCache[packPkg]?.let { return it }
    val map = HashMap<String, String>()
    runCatching {
      val res: Resources = pm.getResourcesForApplication(packPkg)
      val xmlId = res.getIdentifier("appfilter", "xml", packPkg)
      if (xmlId != 0) {
        res.getXml(xmlId).use { parser -> parseAppFilter(parser, map) }
      } else {
        res.assets.open("appfilter.xml").use { input ->
          val factory = XmlPullParserFactory.newInstance()
          val parser = factory.newPullParser()
          parser.setInput(input, "UTF-8")
          parseAppFilter(parser, map)
        }
      }
    }
    appFilterCache[packPkg] = map
    return map
  }

  private fun parseAppFilter(parser: XmlPullParser, out: MutableMap<String, String>) {
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
      if (event == XmlPullParser.START_TAG && parser.name == "item") {
        val comp = parser.getAttributeValue(null, "component")?.trim()?.lowercase()
        val drawable = parser.getAttributeValue(null, "drawable")?.trim()
        if (!comp.isNullOrBlank() && !drawable.isNullOrBlank()) {
          out[comp] = drawable
        }
      }
      event = parser.next()
    }
  }

  private fun Drawable.toIconBitmap(maxPx: Int): ImageBitmap {
    if (this is BitmapDrawable && bitmap != null && bitmap.width <= maxPx && bitmap.height <= maxPx) {
      return bitmap.asImageBitmap()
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
    return bmp.asImageBitmap()
  }
}
