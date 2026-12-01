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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import net.biodiscus.kioskmode.R
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.ScreenOrientation

@Composable
internal fun SettingsScreen(
    settings: KioskSettings,
    apiToken: String,
    ipAddress: String?,
    onSave: (KioskSettings) -> Unit,
    onClose: () -> Unit,
) {
    var draft by remember { mutableStateOf(SettingsDraft.from(settings)) }
    val settingsToSave = draft.toSettingsOrNull()

    BackHandler(onBack = onClose)
    FormScreen {
        Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
        SettingsTextField(
            value = draft.startUrl,
            onValueChange = { draft = draft.copy(startUrl = it) },
            labelResource = R.string.settings_start_url,
            isValid = draft.isStartUrlValid,
            hintResource = R.string.settings_start_url_hint,
            keyboardType = KeyboardType.Uri,
        )
        OrientationChoice(selected = draft.orientation, onSelected = { draft = draft.copy(orientation = it) })
        SettingsTextField(
            value = draft.brightnessPercent,
            onValueChange = { draft = draft.copy(brightnessPercent = it) },
            labelResource = R.string.settings_brightness,
            isValid = draft.isBrightnessPercentValid,
            hintResource = R.string.settings_percent_hint,
            keyboardType = KeyboardType.Number,
        )
        SettingsTextField(
            value = draft.darkDelaySeconds,
            onValueChange = { draft = draft.copy(darkDelaySeconds = it) },
            labelResource = R.string.settings_dark_delay,
            isValid = draft.isDarkDelaySecondsValid,
            hintResource = R.string.settings_dark_delay_hint,
            keyboardType = KeyboardType.Number,
        )
        SettingsSwitch(
            labelResource = R.string.settings_presence,
            isEnabled = draft.isPresenceEnabled,
            onEnabledChange = { draft = draft.copy(isPresenceEnabled = it) },
        )
        SettingsSwitch(
            labelResource = R.string.settings_night_mode,
            isEnabled = draft.isNightModeEnabled,
            onEnabledChange = { draft = draft.copy(isNightModeEnabled = it) },
        )
        SettingsTextField(
            value = draft.nightModeStart,
            onValueChange = { draft = draft.copy(nightModeStart = it) },
            labelResource = R.string.settings_night_mode_start,
            isValid = draft.isNightModeStartValid,
            hintResource = R.string.settings_time_hint,
            keyboardType = KeyboardType.Text,
        )
        SettingsTextField(
            value = draft.nightModeEnd,
            onValueChange = { draft = draft.copy(nightModeEnd = it) },
            labelResource = R.string.settings_night_mode_end,
            isValid = draft.isNightModeEndValid,
            hintResource = R.string.settings_time_hint,
            keyboardType = KeyboardType.Text,
        )
        SettingsTextField(
            value = draft.nightBrightnessPercent,
            onValueChange = { draft = draft.copy(nightBrightnessPercent = it) },
            labelResource = R.string.settings_night_brightness,
            isValid = draft.isNightBrightnessPercentValid,
            hintResource = R.string.settings_percent_hint,
            keyboardType = KeyboardType.Number,
        )
        SettingsSwitch(
            labelResource = R.string.settings_api,
            isEnabled = draft.isApiEnabled,
            onEnabledChange = { draft = draft.copy(isApiEnabled = it) },
        )
        SettingsTextField(
            value = draft.apiPort,
            onValueChange = { draft = draft.copy(apiPort = it) },
            labelResource = R.string.settings_api_port,
            isValid = draft.isApiPortValid,
            hintResource = R.string.settings_api_port_hint,
            keyboardType = KeyboardType.Number,
        )
        TabletAddress(ipAddress)
        ApiToken(apiToken)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { if (settingsToSave != null) onSave(settingsToSave) },
                enabled = settingsToSave != null,
            ) {
                Text(stringResource(R.string.settings_save))
            }
            TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
        }
    }
}

@Composable
private fun TabletAddress(ipAddress: String?) {
    Text(text = stringResource(R.string.settings_ip_address), style = MaterialTheme.typography.titleMedium)
    Text(text = ipAddress ?: stringResource(R.string.settings_ip_address_unknown), fontFamily = FontFamily.Monospace)
}

@Composable
private fun ApiToken(token: String) {
    Text(text = stringResource(R.string.settings_api_token), style = MaterialTheme.typography.titleMedium)
    Text(text = token, fontFamily = FontFamily.Monospace)
}

@Composable
private fun SettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes labelResource: Int,
    isValid: Boolean,
    @StringRes hintResource: Int,
    keyboardType: KeyboardType,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelResource)) },
        isError = !isValid,
        supportingText = { Text(stringResource(hintResource)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SettingsSwitch(@StringRes labelResource: Int, isEnabled: Boolean, onEnabledChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = stringResource(labelResource), style = MaterialTheme.typography.titleMedium)
        Switch(checked = isEnabled, onCheckedChange = onEnabledChange)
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
