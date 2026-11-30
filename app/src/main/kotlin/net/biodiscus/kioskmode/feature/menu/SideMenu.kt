package net.biodiscus.kioskmode.feature.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import net.biodiscus.kioskmode.R

private val MENU_WIDTH = 320.dp
private val MENU_PADDING = 12.dp
private val EDGE_STRIP_WIDTH = 32.dp
private const val SCRIM_MAX_ALPHA = 0.5f

@Composable
internal fun SideMenu(
    onSettingsClick: () -> Unit,
    onGoToStartUrlClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val menuWidthPixels = with(LocalDensity.current) { MENU_WIDTH.toPx() }
    val menuState = remember(menuWidthPixels) { SideMenuState(menuWidthPixels) }
    val coroutineScope = rememberCoroutineScope()
    val closeMenu: () -> Unit = { coroutineScope.launch { menuState.close() } }

    val dragState = rememberDraggableState(menuState::dragBy)
    val sizeModifier = if (menuState.isVisible) {
        Modifier.fillMaxSize()
    } else {
        Modifier.fillMaxHeight().width(EDGE_STRIP_WIDTH)
    }

    // One node for both states, so the drag that opens the menu keeps going after the strip grows.
    Box(
        modifier = modifier
            .then(sizeModifier)
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                onDragStopped = { menuState.settle() },
            ),
    ) {
        if (menuState.isVisible) {
            BackHandler(onBack = closeMenu)
            Scrim(alpha = SCRIM_MAX_ALPHA * menuState.revealedFraction, onClick = closeMenu)
            MenuPanel(
                menuState = menuState,
                onSettingsClick = {
                    closeMenu()
                    onSettingsClick()
                },
                onGoToStartUrlClick = {
                    closeMenu()
                    onGoToStartUrlClick()
                },
            )
        }
    }
}

@Composable
private fun Scrim(alpha: Float, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = alpha))
            .clickable(interactionSource = null, indication = null, onClick = onClick),
    )
}

@Composable
private fun MenuPanel(menuState: SideMenuState, onSettingsClick: () -> Unit, onGoToStartUrlClick: () -> Unit) {
    val hiddenPixels = menuState.revealedPixels - with(LocalDensity.current) { MENU_WIDTH.toPx() }

    Surface(
        modifier = Modifier
            .offset { IntOffset(hiddenPixels.roundToInt(), 0) }
            .fillMaxHeight()
            .width(MENU_WIDTH),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(MENU_PADDING)) {
            SideMenuItem(label = stringResource(R.string.menu_settings), onClick = onSettingsClick)
            SideMenuItem(label = stringResource(R.string.menu_go_to_start_url), onClick = onGoToStartUrlClick)
        }
    }
}

@Composable
private fun SideMenuItem(label: String, onClick: () -> Unit) {
    NavigationDrawerItem(label = { Text(label) }, selected = false, onClick = onClick)
}
