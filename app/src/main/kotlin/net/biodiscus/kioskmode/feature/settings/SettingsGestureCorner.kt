package net.biodiscus.kioskmode.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val CORNER_SIZE = 96.dp

@Composable
internal fun SettingsGestureCorner(onGestureCompleted: () -> Unit, modifier: Modifier = Modifier) {
    val tapSequenceDetector = remember { TapSequenceDetector() }

    Box(
        modifier = modifier
            .size(CORNER_SIZE)
            .clickable(interactionSource = null, indication = null) {
                if (tapSequenceDetector.registerTapCompletesSequence()) onGestureCompleted()
            },
    )
}
