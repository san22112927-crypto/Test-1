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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.customize.CustomizeRouterHost
import com.example.ui.theme.RapidsLauncherTheme
import com.example.viewmodel.CustomizeSectionId
import com.example.viewmodel.LauncherRoute
import com.example.viewmodel.LauncherViewModel

class CustomizeActivity : FragmentActivity() {

  companion object {
    const val EXTRA_ROUTE_TYPE = "com.example.ROUTE_TYPE"
    const val EXTRA_SECTION_NAME = "com.example.SECTION_NAME"
    const val EXTRA_VAULT_TITLE = "com.example.VAULT_TITLE"
    const val EXTRA_VAULT_PACKAGES = "com.example.VAULT_PACKAGES"

    fun createIntent(context: Context, route: LauncherRoute = LauncherRoute.Customize): Intent =
      Intent(context, CustomizeActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        when (route) {
          LauncherRoute.Home,
          LauncherRoute.Customize -> putExtra(EXTRA_ROUTE_TYPE, "customize")
          is LauncherRoute.CustomizeSection -> {
            putExtra(EXTRA_ROUTE_TYPE, "section")
            putExtra(EXTRA_SECTION_NAME, route.section.name)
          }
          is LauncherRoute.PrivateVault -> {
            putExtra(EXTRA_ROUTE_TYPE, "vault")
            putExtra(EXTRA_VAULT_TITLE, route.title)
            putExtra(EXTRA_VAULT_PACKAGES, route.filterPackages?.toTypedArray())
          }
        }
      }
  }

  private val viewModel: LauncherViewModel by viewModels()

  private fun parseRoute(intent: Intent?): LauncherRoute {
    return when (intent?.getStringExtra(EXTRA_ROUTE_TYPE)) {
      "section" -> {
        val raw = intent.getStringExtra(EXTRA_SECTION_NAME)
        val section = enumValues<CustomizeSectionId>().firstOrNull { it.name == raw }
        if (section != null) LauncherRoute.CustomizeSection(section) else LauncherRoute.Customize
      }
      "vault" -> {
        val title = intent.getStringExtra(EXTRA_VAULT_TITLE) ?: "Hidden Apps"
        val pkgs = intent.getStringArrayExtra(EXTRA_VAULT_PACKAGES)?.toSet()
        LauncherRoute.PrivateVault(title, pkgs)
      }
      else -> LauncherRoute.Customize
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    viewModel.useExternalCustomizeActivity = false
    if (savedInstanceState == null) {
      viewModel.seedInitialRoute(parseRoute(intent))
    }

    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val activeAccentArgb =
        remember(state.settings.activeThemeId, state.settings.alphabetNav.activeColorArgb, state.themes.size) {
          state.themes.firstOrNull { it.id == state.settings.activeThemeId }?.accentColorArgb
            ?: state.settings.alphabetNav.activeColorArgb
        }
      val isLightTheme = state.settings.uiSurface.isLightSurface

      LaunchedEffect(isLightTheme) {
        enableEdgeToEdge(
          statusBarStyle =
            if (isLightTheme) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            else SystemBarStyle.dark(Color.TRANSPARENT),
          navigationBarStyle =
            if (isLightTheme) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            else SystemBarStyle.dark(Color.TRANSPARENT),
        )
      }

      LaunchedEffect(Unit) {
        viewModel.arrangeModeRequested.collect {
          viewModel.setHomeArrangeMode(false)
          startActivity(MainActivity.createArrangeIntent(this@CustomizeActivity))
          finish()
        }
      }

      val handleBack: () -> Unit = {
        if (state.routeStack.size > 1) {
          viewModel.navigateBack()
        } else {
          finish()
        }
      }

      RapidsLauncherTheme(
        darkTheme = !isLightTheme,
        dynamicColor = false,
        accentArgb = activeAccentArgb,
      ) {
        BackHandler(enabled = true, onBack = handleBack)
        if (!state.settingsLoaded) {
          Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        } else {
          CustomizeRouterHost(
            route = state.currentRoute,
            state = state,
            viewModel = viewModel,
            onNavigate = { next -> viewModel.navigateTo(next) },
            onBack = handleBack,
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    viewModel.seedInitialRoute(parseRoute(intent))
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshPermissionsAndSessions()
  }
}
