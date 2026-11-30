package net.biodiscus.kioskmode.feature.settings

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import net.biodiscus.kioskmode.R
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.ScreenOrientation
import net.biodiscus.kioskmode.core.settings.isValidStartUrl

@Composable
internal fun SettingsScreen(settings: KioskSettings, onSave: (KioskSettings) -> Unit, onClose: () -> Unit) {
    var startUrl by remember { mutableStateOf(settings.startUrl) }
    var orientation by remember { mutableStateOf(settings.orientation) }
    val trimmedStartUrl = startUrl.trim()
    val isStartUrlValid = isValidStartUrl(trimmedStartUrl)

    BackHandler(onBack = onClose)
    FormScreen {
        Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = startUrl,
            onValueChange = { startUrl = it },
            label = { Text(stringResource(R.string.settings_start_url)) },
            isError = !isStartUrlValid,
            supportingText = { Text(stringResource(R.string.settings_start_url_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
        )
        OrientationChoice(selected = orientation, onSelected = { orientation = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onSave(KioskSettings(trimmedStartUrl, orientation)) },
                enabled = isStartUrlValid,
            ) {
                Text(stringResource(R.string.settings_save))
            }
            TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
        }
    }
}

@Composable
private fun OrientationChoice(selected: ScreenOrientation, onSelected: (ScreenOrientation) -> Unit) {
    Text(text = stringResource(R.string.settings_orientation), style = MaterialTheme.typography.titleMedium)
    Row(modifier = Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        ScreenOrientation.entries.forEach { orientation ->
            Row(
                modifier = Modifier.selectable(
                    selected = orientation == selected,
                    onClick = { onSelected(orientation) },
                    role = Role.RadioButton,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = orientation == selected, onClick = null)
                Text(text = stringResource(orientation.labelResource()), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@StringRes
private fun ScreenOrientation.labelResource(): Int = when (this) {
    ScreenOrientation.LANDSCAPE -> R.string.orientation_landscape
    ScreenOrientation.PORTRAIT -> R.string.orientation_portrait
}
