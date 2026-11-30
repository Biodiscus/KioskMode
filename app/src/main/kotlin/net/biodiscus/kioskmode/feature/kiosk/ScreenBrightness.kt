package net.biodiscus.kioskmode.feature.kiosk

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

private const val PERCENT_DIVISOR = 100f

@Composable
internal fun ApplyBrightness(brightnessPercent: Int) {
    val activity = checkNotNull(LocalActivity.current) { "The brightness must be applied in an activity" }
    LaunchedEffect(brightnessPercent) {
        val attributes = activity.window.attributes
        attributes.screenBrightness = brightnessPercent / PERCENT_DIVISOR
        activity.window.attributes = attributes
    }
}
