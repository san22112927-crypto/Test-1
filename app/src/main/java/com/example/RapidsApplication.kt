package com.example

import android.app.Application
import com.example.audio.WelcomeAudioEngine
import com.example.data.apps.AppFoldersRepository
import com.example.data.apps.InstalledAppsRepository
import com.example.data.local.RapidsDatabase
import com.example.data.media.MediaControllerRepository
import com.example.data.notifications.NotificationSummaryRepository
import com.example.data.preferences.SettingsRepository
import com.example.security.UsageBreakerManager
import com.example.security.ZenModeManager
import com.example.widget.RapidsAppWidgetHost

class RapidsApplication : Application() {

  val database: RapidsDatabase by lazy { RapidsDatabase.getInstance(this) }

  val settingsRepository: SettingsRepository by lazy {
    SettingsRepository(applicationContext, database.themePresetDao())
  }

  val installedAppsRepository: InstalledAppsRepository by lazy {
    InstalledAppsRepository(applicationContext, database.appCustomizationDao(), settingsRepository)
  }

  val appFoldersRepository: AppFoldersRepository by lazy {
    AppFoldersRepository(database.appFolderDao())
  }

  val notificationSummaryRepository: NotificationSummaryRepository by lazy {
    NotificationSummaryRepository.getInstance(applicationContext)
  }

  val mediaControllerRepository: MediaControllerRepository by lazy {
    MediaControllerRepository(applicationContext)
  }

  val widgetHost: RapidsAppWidgetHost by lazy {
    RapidsAppWidgetHost(applicationContext, database.placedWidgetDao())
  }

  val zenModeManager: ZenModeManager by lazy {
    ZenModeManager(applicationContext)
  }

  val usageBreakerManager: UsageBreakerManager by lazy {
    UsageBreakerManager(applicationContext, database.appUsageRuleDao(), database.appCustomizationDao())
  }

  val welcomeAudioEngine: WelcomeAudioEngine by lazy {
    WelcomeAudioEngine(applicationContext)
  }

  override fun onCreate() {
    super.onCreate()
    widgetHost.ensureListening()
  }
}
