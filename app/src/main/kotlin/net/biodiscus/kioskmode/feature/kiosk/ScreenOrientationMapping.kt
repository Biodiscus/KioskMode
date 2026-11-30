package net.biodiscus.kioskmode.feature.kiosk

import android.content.pm.ActivityInfo
import net.biodiscus.kioskmode.core.settings.ScreenOrientation

internal fun ScreenOrientation.toRequestedOrientation(): Int = when (this) {
    ScreenOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    ScreenOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
}
