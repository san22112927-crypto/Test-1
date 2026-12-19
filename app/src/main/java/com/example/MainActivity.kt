package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.customize.CustomizeRouterHost
import com.example.ui.theme.RapidsLauncherTheme
import com.example.viewmodel.LauncherRoute
import com.example.viewmodel.LauncherViewModel

class MainActivity : FragmentActivity() {

  companion object {
    const val EXTRA_START_ARRANGE = "com.example.START_ARRANGE"

    fun createArrangeIntent(context: Context): Intent =
      Intent(context, MainActivity::class.java).apply {
        action = Intent.ACTION_MAIN
        addCategory(Intent.CATEGORY_HOME)
        putExtra(EXTRA_START_ARRANGE, true)
        addFlags(
          Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_SINGLE_TOP or
            Intent.FLAG_ACTIVITY_CLEAR_TOP
        )
      }
  }

  private val viewModel: LauncherViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    viewModel.useExternalCustomizeActivity = true
    if (intent?.getBooleanExtra(EXTRA_START_ARRANGE, false) == true) {
      viewModel.setHomeArrangeMode(true)
    }

    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val activeAccentArgb =
        remember(state.settings.activeThemeId, state.settings.alphabetNav.activeColorArgb, state.themes.size) {
          state.themes.firstOrNull { it.id == state.settings.activeThemeId }?.accentColorArgb
            ?: state.settings.alphabetNav.activeColorArgb
        }
      val isLightSurface = state.settings.uiSurface.isLightSurface

      LaunchedEffect(isLightSurface) {
        enableEdgeToEdge(
          statusBarStyle =
            if (isLightSurface) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            else SystemBarStyle.dark(Color.TRANSPARENT),
          navigationBarStyle =
            if (isLightSurface) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            else SystemBarStyle.dark(Color.TRANSPARENT),
        )
      }

      LaunchedEffect(Unit) {
        viewModel.openCustomizeExternal.collect { route ->
          startActivity(CustomizeActivity.createIntent(this@MainActivity, route))
        }
      }

      val showOnboarding = state.settingsLoaded && !state.settings.general.onboardingCompleted
      val onboardingAudioEnabled = state.settings.general.onboardingAudioEnabled

      LaunchedEffect(showOnboarding, onboardingAudioEnabled) {
        if (showOnboarding && onboardingAudioEnabled) {
          viewModel.welcomeAudio.startOnboardingAmbient()
        } else {
          viewModel.welcomeAudio.stopOnboardingAmbient()
        }
      }

      DisposableEffect(Unit) {
        onDispose {
          viewModel.welcomeAudio.stopOnboardingAmbient()
        }
      }

      RapidsLauncherTheme(
        darkTheme = !isLightSurface,
        dynamicColor = false,
        accentArgb = activeAccentArgb,
      ) {
        if (!state.settingsLoaded) {
          Box(modifier = Modifier.fillMaxSize().background(ComposeColor(0xFF060709)))
        } else if (showOnboarding) {
          BackHandler(enabled = true) {
            viewModel.welcomeAudio.stopOnboardingAmbient()
            viewModel.completeOnboarding()
          }
          OnboardingScreen(
            audioEnabled = onboardingAudioEnabled,
            onToggleAudio = { enabled ->
              viewModel.setOnboardingAudioEnabled(enabled)
              if (!enabled) viewModel.welcomeAudio.stopOnboardingAmbient()
            },
            onSkip = {
              viewModel.welcomeAudio.stopOnboardingAmbient()
              viewModel.completeOnboarding()
            },
            onFinish = {
              viewModel.welcomeAudio.stopOnboardingAmbient()
              viewModel.completeOnboarding()
            },
          )
        } else {
          BackHandler(enabled = true) {
            viewModel.onBackPressed()
          }

          if (state.currentRoute == LauncherRoute.Home) {
            HomeScreen(state = state, viewModel = viewModel)
          } else {
            CustomizeRouterHost(
              route = state.currentRoute,
              state = state,
              viewModel = viewModel,
              onNavigate = { route -> viewModel.navigateTo(route) },
              onBack = { viewModel.navigateBack() },
            )
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (intent.getBooleanExtra(EXTRA_START_ARRANGE, false)) {
      viewModel.setHomeArrangeMode(true)
    } else if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
      viewModel.onHomePressed()
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshPermissionsAndSessions()
  }

  override fun onPause() {
    viewModel.welcomeAudio.stopOnboardingAmbient()
    super.onPause()
  }

  override fun onDestroy() {
    viewModel.welcomeAudio.stopOnboardingAmbient()
    super.onDestroy()
  }
}
