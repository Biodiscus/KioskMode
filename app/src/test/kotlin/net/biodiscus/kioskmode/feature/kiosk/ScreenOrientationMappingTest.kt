package net.biodiscus.kioskmode.feature.kiosk

import android.content.pm.ActivityInfo
import net.biodiscus.kioskmode.core.settings.ScreenOrientation
import org.junit.Assert.assertEquals
import org.junit.Test

internal class ScreenOrientationMappingTest {

    @Test
    fun `landscape locks the screen to landscape`() {
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, ScreenOrientation.LANDSCAPE.toRequestedOrientation())
    }

    @Test
    fun `portrait locks the screen to portrait`() {
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, ScreenOrientation.PORTRAIT.toRequestedOrientation())
    }
}
