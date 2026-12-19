package com.example.ui.screens.customize

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import com.example.viewmodel.CustomizeSectionId
import com.example.viewmodel.LauncherRoute
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel

@Composable
fun CustomizeRouterHost(
  route: LauncherRoute,
  state: LauncherUiState,
  viewModel: LauncherViewModel,
  onNavigate: (LauncherRoute) -> Unit,
  onBack: () -> Unit,
) {
  AnimatedContent(
    targetState = route,
    contentKey = { r ->
      when (r) {
        LauncherRoute.Home -> "home"
        LauncherRoute.Customize -> "customize"
        is LauncherRoute.CustomizeSection -> "sec_${r.section.name}"
        is LauncherRoute.PrivateVault -> "vault_${r.title}"
      }
    },
    transitionSpec = {
      val isReturningRoot = targetState == LauncherRoute.Customize
      val enter =
        if (isReturningRoot) {
          fadeIn(tween(180, easing = FastOutSlowInEasing))
        } else {
          fadeIn(tween(180, easing = FastOutSlowInEasing)) +
            slideInHorizontally(tween(190, easing = FastOutSlowInEasing)) { it / 12 }
        }
      val exit =
        if (isReturningRoot) {
          fadeOut(tween(150)) + slideOutHorizontally(tween(160)) { it / 12 }
        } else {
          fadeOut(tween(140))
        }
      enter.togetherWith(exit)
    },
    label = "customize_route_transition",
  ) { activeRoute ->
    when (activeRoute) {
      LauncherRoute.Home,
      LauncherRoute.Customize -> {
        CustomizeDashboardScreen(
          state = state,
          viewModel = viewModel,
          onBack = onBack,
          onSelectSection = { sec -> onNavigate(LauncherRoute.CustomizeSection(sec)) },
        )
      }
      is LauncherRoute.CustomizeSection -> {
        when (activeRoute.section) {
          CustomizeSectionId.UI_SURFACES ->
            UiSurfacesStudioScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.WALLPAPER_STUDIO ->
            WallpaperStudioScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.CLOCK_STUDIO ->
            ClockStudioScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.TYPOGRAPHY_STUDIO ->
            TypographyStudioScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.THEME_STUDIO ->
            ThemeStudioScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.APP_LIST ->
            AppListSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.ALPHABET_NAV ->
            AlphabetNavSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.FLOATING_BUTTON ->
            FloatingButtonSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.APP_FOLDERS ->
            AppFoldersSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.USAGE_BREAKER ->
            UsageBreakerSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.SECRET_GESTURE ->
            SecretGestureSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.WIDGETS ->
            WidgetsSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.MUSIC_PLAYER ->
            MusicPlayerSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.NOTIFICATIONS ->
            NotificationsSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.APP_LOCK ->
            AppLockSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.ZEN_MODE ->
            ZenModeSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.HIDDEN_APPS ->
            HiddenAppsScreen(state = state, viewModel = viewModel, onBack = onBack)
          CustomizeSectionId.GENERAL ->
            GeneralSettingsScreen(state = state, viewModel = viewModel, onBack = onBack)
        }
      }
      is LauncherRoute.PrivateVault -> {
        PrivateVaultScreen(
          title = activeRoute.title,
          filterPackages = activeRoute.filterPackages,
          state = state,
          viewModel = viewModel,
          onBack = onBack,
        )
      }
    }
  }
}
