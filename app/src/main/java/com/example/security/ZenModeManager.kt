package com.example.security

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.example.model.InstalledApp
import com.example.model.ZenModeSettings
import java.util.Calendar

class ZenModeManager(private val context: Context) {

  fun isZenCurrentlyEnforced(settings: ZenModeSettings, nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (settings.active) {
      if (settings.endsAtEpochMillis == 0L || nowMillis < settings.endsAtEpochMillis) {
        return true
      }
    }
    if (settings.scheduleEnabled) {
      val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
      val hour = cal.get(Calendar.HOUR_OF_DAY)
      val start = settings.scheduleStartHour
      val end = settings.scheduleEndHour
      return if (start <= end) {
        hour in start until end
      } else {
        hour >= start || hour < end
      }
    }
    return false
  }

  fun isAppRestricted(app: InstalledApp, settings: ZenModeSettings, nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (!isZenCurrentlyEnforced(settings, nowMillis)) return false
    if (app.packageName in settings.exceptionPackages) return false
    return app.isZenRestricted
  }

  fun remainingMinutes(settings: ZenModeSettings, nowMillis: Long = System.currentTimeMillis()): Int {
    if (!settings.active || settings.endsAtEpochMillis <= nowMillis) return 0
    return (((settings.endsAtEpochMillis - nowMillis) / 60_000L) + 1).toInt()
  }

  fun hasUsageStatsPermission(): Boolean = true

  fun openDigitalWellbeingOrSettings() {
    runCatching {
      val intent =
        Intent(Settings.ACTION_SETTINGS).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
    }
  }
}
