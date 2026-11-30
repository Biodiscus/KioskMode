package net.biodiscus.kioskmode.feature.settings

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import net.biodiscus.kioskmode.R
import net.biodiscus.kioskmode.core.pin.MAX_PIN_LENGTH
import net.biodiscus.kioskmode.core.pin.MIN_PIN_LENGTH
import net.biodiscus.kioskmode.core.pin.isValidPin

@Composable
internal fun PinSetupScreen(onPinChosen: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val canSave = isValidPin(pin) && pin == confirmation

    FormScreen {
        Text(text = stringResource(R.string.pin_setup_title), style = MaterialTheme.typography.headlineMedium)
        Text(text = stringResource(R.string.pin_setup_message, MIN_PIN_LENGTH, MAX_PIN_LENGTH))
        PinTextField(value = pin, onValueChange = { pin = it }, label = stringResource(R.string.pin_label))
        PinTextField(
            value = confirmation,
            onValueChange = { confirmation = it },
            label = stringResource(R.string.pin_confirmation_label),
        )
        Button(onClick = { onPinChosen(pin) }, enabled = canSave) {
            Text(stringResource(R.string.pin_setup_save))
        }
    }
}
