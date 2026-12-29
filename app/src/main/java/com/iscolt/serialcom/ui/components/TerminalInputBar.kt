package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.serial.SerialSendMode
import com.iscolt.serialcom.serial.SerialSessionState

@Composable
fun TerminalInputBar(
    input: String,
    inputFocused: Boolean,
    inputError: Boolean,
    sendMode: SerialSendMode,
    devicePaths: List<String>,
    sendTargetPath: String?,
    targetScrollState: androidx.compose.foundation.ScrollState,
    runtime: SerialRuntimeState,
    onInputChange: (String) -> Unit,
    onInputFocusChange: (Boolean) -> Unit,
    onTargetSelected: (String) -> Unit,
    onToggleSendMode: () -> Unit,
    onShowAccessDetails: () -> Unit,
    onSend: () -> Unit,
    hexInputInvalid: String
) {
    val inputShape = RoundedCornerShape(28.dp)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (devicePaths.size > 1) Arrangement.spacedBy(8.dp) else Arrangement.End
        ) {
            if (devicePaths.size > 1) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(targetScrollState),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.terminal_send_target), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    devicePaths.forEach { path ->
                        FilterChip(
                            selected = sendTargetPath == path,
                            onClick = { onTargetSelected(path) },
                            label = { Text(path.substringAfterLast('/')) }
                        )
                    }
                }
            }
            FilterChip(
                selected = sendMode == SerialSendMode.HEX,
                onClick = onToggleSendMode,
                label = { Text(stringResource(if (sendMode == SerialSendMode.HEX) R.string.display_mode_hex else R.string.display_mode_text)) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f).height(56.dp).clip(inputShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = if (inputFocused) 2.dp else 1.dp,
                        color = if (inputFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = inputShape
                    )
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (runtime.lastError != null && runtime.state in setOf(SerialSessionState.ERROR, SerialSessionState.DISCONNECTED)) {
                    IconButton(onClick = onShowAccessDetails, modifier = Modifier.size(40.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_warning),
                            contentDescription = stringResource(R.string.serial_access_status_icon_description),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                BasicTextField(
                    value = input,
                    onValueChange = onInputChange,
                    modifier = Modifier.weight(1f).onFocusChanged { onInputFocusChange(it.isFocused) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    decorationBox = { field ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (input.isEmpty()) {
                                Text(
                                    stringResource(if (sendMode == SerialSendMode.HEX) R.string.terminal_hex_input_hint else R.string.terminal_input_hint),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            field()
                        }
                    }
                )
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(if (input.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(enabled = input.isNotBlank(), onClick = onSend),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.ic_send),
                        contentDescription = stringResource(R.string.send_icon_description),
                        tint = if (input.isNotBlank()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        if (inputError) {
            Text(hexInputInvalid, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp, top = 4.dp))
        }
    }
}
