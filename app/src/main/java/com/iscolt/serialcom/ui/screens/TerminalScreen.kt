package com.iscolt.serialcom.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class TerminalMessage(
    val text: String,
    val timestamp: String?,
    val isTx: Boolean
)

@Composable
fun TerminalScreen(
    session: SessionItem,
    expanded: Boolean,
    showTimestamp: Boolean,
    showFullTimestamp: Boolean
) {
    var input by remember { mutableStateOf("") }
    var inputFocused by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<TerminalMessage>() }
    val txLabel = stringResource(R.string.tx_prefix).trim()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun sendInput(clearFocus: Boolean = false) {
        if (input.isNotBlank()) {
            messages += TerminalMessage(
                text = input,
                timestamp = if (showTimestamp) {
                    if (showFullTimestamp) {
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    } else {
                        LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    }
                } else {
                    null
                },
                isTx = true
            )
            input = ""
        }
        if (clearFocus) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusAndHideKeyboardOnTap()
            .padding(horizontal = if (expanded) 24.dp else 16.dp, vertical = 12.dp)
            .imePadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface), RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                messages.forEach { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (message.isTx) txLabel else stringResource(R.string.rx_prefix),
                            modifier = Modifier
                                .width(20.dp)
                                .alignByBaseline(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge
                        )
                        message.timestamp?.let { timestamp ->
                            Text(
                                text = stringResource(R.string.terminal_timestamp_format, timestamp),
                                modifier = Modifier.alignByBaseline(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            text = message.text,
                            modifier = Modifier.alignByBaseline(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        val inputShape = RoundedCornerShape(28.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(inputShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = if (inputFocused) 2.dp else 1.dp,
                    color = if (inputFocused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    shape = inputShape
                )
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { inputFocused = it.isFocused },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendInput(clearFocus = true) }),
                decorationBox = { field ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) {
                            Text(
                                stringResource(R.string.terminal_input_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        field()
                    }
                }
            )

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (input.isNotBlank()) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable(enabled = input.isNotBlank(), onClick = { sendInput(clearFocus = true) }),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = stringResource(R.string.send_icon_description),
                    tint = if (input.isNotBlank()) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}






