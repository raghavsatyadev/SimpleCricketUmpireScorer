package io.github.raghavsatyadev.library.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.ErrorDialog
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.components.sampleDashboardRecords
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import io.github.raghavsatyadev.library.support.navigation.AppNavHost
import io.github.raghavsatyadev.library.support.navigation.AppRoutes
import io.github.raghavsatyadev.library.support.preferences.LocalUmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import io.github.raghavsatyadev.library.ui.dashboard.DashboardContent
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(viewModel: MainViewModel = koinViewModel()) {
  val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
  val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
  val onboardingCompleted = LocalUmpirePreset.current?.preset?.onboardingCompleted ?: true
  val startRoute = remember {
    if (onboardingCompleted) AppRoutes.Dashboard else AppRoutes.Onboarding
  }

  MainScreenContent(
    isLoading = isLoading,
    errorMessage = errorMessage,
    onDismissError = viewModel::dismissError,
  ) {
    AppNavHost(startRoute)
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainScreenContent(
  isLoading: Boolean,
  modifier: Modifier = Modifier,
  errorMessage: String? = null,
  onDismissError: () -> Unit = {},
  content: @Composable () -> Unit,
) {
  val motion = MaterialTheme.motionScheme

  errorMessage?.let { message ->
    ErrorDialog(
      errorCode = ErrorCode.UNKNOWN_ERROR,
      errorMessage = message,
      onDismiss = onDismissError,
    )
  }

  Box(modifier = modifier.fillMaxSize().background(color = MaterialTheme.colorScheme.surface)) {
    content()

    AnimatedVisibility(
      visible = isLoading,
      enter = fadeIn(motion.fastEffectsSpec()),
      exit = fadeOut(motion.fastEffectsSpec()),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
            .pointerInput(Unit) {
              awaitPointerEventScope {
                while (true) {
                  awaitPointerEvent().changes.forEach { it.consume() }
                }
              }
            },
        contentAlignment = Alignment.Center,
      ) {
        GlassPanel(
          shape = RoundedCornerShape(24.dp),
          hue = LocalAppEnergyHue.current,
          glow = { 0.65f },
        ) {
          Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
            EnergyOpenRing(size = 44.dp)
          }
        }
      }
    }
  }
}

@LightRealDevicePreview
@Composable
private fun MainScreenIdleLightPreview() {
  AppTheme(darkTheme = false) {
    MainScreenContent(isLoading = false) {
      DashboardContent(
        matchRecords = sampleDashboardRecords(),
        loaded = true,
        onAddMatchClick = {},
        onMatchClick = {},
        onCopyMatchRecord = {},
        onDeleteMatchRecord = {},
      )
    }
  }
}

@DarkRealDevicePreview
@Composable
private fun MainScreenIdleDarkPreview() {
  AppTheme(darkTheme = true) {
    MainScreenContent(isLoading = false) {
      DashboardContent(
        matchRecords = sampleDashboardRecords(),
        loaded = true,
        onAddMatchClick = {},
        onMatchClick = {},
        onCopyMatchRecord = {},
        onDeleteMatchRecord = {},
      )
    }
  }
}

@LightRealDevicePreview
@Composable
private fun MainScreenLoadingLightPreview() {
  AppTheme(darkTheme = false) {
    MainScreenContent(isLoading = true) {
      DashboardContent(
        matchRecords = sampleDashboardRecords(),
        loaded = true,
        onAddMatchClick = {},
        onMatchClick = {},
        onCopyMatchRecord = {},
        onDeleteMatchRecord = {},
      )
    }
  }
}

@DarkRealDevicePreview
@Composable
private fun MainScreenLoadingDarkPreview() {
  AppTheme(darkTheme = true) {
    MainScreenContent(isLoading = true) {
      DashboardContent(
        matchRecords = sampleDashboardRecords(),
        loaded = true,
        onAddMatchClick = {},
        onMatchClick = {},
        onCopyMatchRecord = {},
        onDeleteMatchRecord = {},
      )
    }
  }
}
