package net.biodiscus.kioskmode.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.biodiscus.kioskmode.R
import net.biodiscus.kioskmode.core.pin.isValidPin

@Composable
internal fun PinPromptScreen(isPinWrong: Boolean, onPinSubmitted: (String) -> Unit, onCancel: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    val wrongPinMessage = if (isPinWrong) stringResource(R.string.pin_prompt_wrong) else null

    BackHandler(onBack = onCancel)
    FormScreen {
        Text(text = stringResource(R.string.pin_prompt_title), style = MaterialTheme.typography.headlineMedium)
        PinTextField(
            value = pin,
            onValueChange = { pin = it },
            label = stringResource(R.string.pin_label),
            errorMessage = wrongPinMessage,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onPinSubmitted(pin) }, enabled = isValidPin(pin)) {
                Text(stringResource(R.string.pin_prompt_unlock))
            }
            TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
        }
    }
}
