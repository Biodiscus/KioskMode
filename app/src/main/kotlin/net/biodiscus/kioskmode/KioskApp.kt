package net.biodiscus.kioskmode

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.biodiscus.kioskmode.feature.kiosk.ApplyBrightness
import net.biodiscus.kioskmode.feature.kiosk.DarkOverlay
import net.biodiscus.kioskmode.feature.kiosk.KioskScreen
import net.biodiscus.kioskmode.feature.kiosk.KioskViewModel
import net.biodiscus.kioskmode.feature.kiosk.ScreenViewModel
import net.biodiscus.kioskmode.feature.menu.SideMenu
import net.biodiscus.kioskmode.feature.settings.PinPromptScreen
import net.biodiscus.kioskmode.feature.settings.PinSetupScreen
import net.biodiscus.kioskmode.feature.settings.SettingsGestureCorner
import net.biodiscus.kioskmode.feature.settings.SettingsScreen
import net.biodiscus.kioskmode.feature.settings.SettingsUiState
import net.biodiscus.kioskmode.feature.settings.SettingsViewModel

@Composable
internal fun KioskApp(
    kioskViewModel: KioskViewModel,
    settingsViewModel: SettingsViewModel,
    screenViewModel: ScreenViewModel,
) {
    val kioskState by kioskViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val screenState by screenViewModel.uiState.collectAsStateWithLifecycle()

    ApplyBrightness(screenState.brightnessPercent)

    when (val state = settingsState) {
        SettingsUiState.Loading -> Unit
        SettingsUiState.PinSetupRequired -> PinSetupScreen(onPinChosen = settingsViewModel::onPinSetupSubmitted)
        else -> Box(modifier = Modifier.fillMaxSize()) {
            KioskScreen(
                uiState = kioskState,
                onRefresh = kioskViewModel::onRefresh,
                onPageLoaded = kioskViewModel::onPageLoaded,
                onPageLoadFailed = kioskViewModel::onPageLoadFailed,
            )
            SettingsGestureCorner(
                onGestureCompleted = settingsViewModel::onSettingsRequested,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
            SideMenu(
                onSettingsClick = settingsViewModel::onSettingsRequested,
                onGoToStartUrlClick = kioskViewModel::onRefresh,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            SettingsOverlay(state, settingsViewModel)
            if (screenState.isDark) DarkOverlay()
        }
    }
}

@Composable
private fun SettingsOverlay(state: SettingsUiState, settingsViewModel: SettingsViewModel) {
    when (state) {
        is SettingsUiState.AskingForPin -> PinPromptScreen(
            isPinWrong = state.isPinWrong,
            onPinSubmitted = settingsViewModel::onPinSubmitted,
            onCancel = settingsViewModel::onSettingsClosed,
        )
        is SettingsUiState.Editing -> SettingsScreen(
            settings = state.settings,
            apiToken = state.apiToken,
            ipAddress = state.ipAddress,
            onSave = settingsViewModel::onSettingsSaved,
            onClose = settingsViewModel::onSettingsClosed,
        )
        SettingsUiState.Loading, SettingsUiState.PinSetupRequired, SettingsUiState.Closed -> Unit
    }
}
