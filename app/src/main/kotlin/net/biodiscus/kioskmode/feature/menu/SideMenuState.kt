package net.biodiscus.kioskmode.feature.menu

import androidx.compose.animation.core.animate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

internal class SideMenuState(private val menuWidthPixels: Float) {

    var revealedPixels by mutableFloatStateOf(0f)
        private set

    val revealedFraction: Float get() = revealedPixels / menuWidthPixels

    val isVisible: Boolean get() = revealedPixels > 0f

    val shouldOpenWhenReleased: Boolean get() = revealedFraction >= OPEN_THRESHOLD_FRACTION

    fun dragBy(distancePixels: Float) {
        revealedPixels = (revealedPixels + distancePixels).coerceIn(0f, menuWidthPixels)
    }

    suspend fun settle() = animateRevealedPixelsTo(if (shouldOpenWhenReleased) menuWidthPixels else 0f)

    suspend fun close() = animateRevealedPixelsTo(0f)

    private suspend fun animateRevealedPixelsTo(targetPixels: Float) {
        animate(initialValue = revealedPixels, targetValue = targetPixels) { value, _ -> revealedPixels = value }
    }

    private companion object {
        const val OPEN_THRESHOLD_FRACTION = 0.5f
    }
}
