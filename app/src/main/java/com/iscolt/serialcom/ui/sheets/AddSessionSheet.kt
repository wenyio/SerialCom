package com.iscolt.serialcom.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.serial.ForwardDirection
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import kotlinx.coroutines.launch

data class NewSessionDraft(
    val kind: SessionKind,
    val devicePath: String,
    val targetPath: String,
    val baudRate: String,
    val targetBaudRate: String,
    val dataBits: String,
    val parity: String,
    val stopBits: String,
    val flowControl: String,
    val lineEnding: String,
    val autoReconnect: Boolean,
    val openAfterCreate: Boolean,
    val forwardDirection: ForwardDirection
)

@Composable
fun AddSessionSheet(
    onDismiss: () -> Unit,
    onCreate: (NewSessionDraft) -> Unit = {},
    commonBaudRates: List<String> = emptyList(),
    onRememberBaudRate: (String) -> Unit = {}
) {
    val formState = rememberNewSessionFormState()
    ConnectionFormSheet(
        title = stringResource(R.string.add_session),
        state = formState.value,
        primaryAction = stringResource(R.string.action_create),
        commonBaudRates = commonBaudRates,
        onRememberBaudRate = onRememberBaudRate,
        onStateChange = { formState.value = it },
        onDismiss = onDismiss,
        onPrimaryAction = {
            onCreate(formState.value.toNewSessionDraft())
            onDismiss()
        }
    )
}

@Composable
fun ConnectionFormSheet(
    title: String,
    state: SessionFormState,
    primaryAction: String,
    commonBaudRates: List<String> = emptyList(),
    onRememberBaudRate: (String) -> Unit = {},
    onStateChange: (SessionFormState) -> Unit,
    onDismiss: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val basicPageScrollState = rememberScrollState()
    val advancedPageScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearFocusAndHideKeyboardOnTap()
            .fillMaxHeight()
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        TabRow(selectedTabIndex = pagerState.currentPage) {
            Tab(
                selected = pagerState.currentPage == 0,
                onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                text = { Text(stringResource(R.string.settings_tab_basic)) }
            )
            Tab(
                selected = pagerState.currentPage == 1,
                onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                text = { Text(stringResource(R.string.settings_tab_advanced)) }
            )
        }
        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fill,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalAlignment = Alignment.Top
        ) { page ->
            if (page == 0) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(basicPageScrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(stringResource(R.string.field_connection_type), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.kind == SessionKind.Serial,
                            onClick = { onStateChange(state.copy(kind = SessionKind.Serial)) },
                            label = { Text(stringResource(R.string.session_type_serial)) }
                        )
                        FilterChip(
                            selected = state.kind == SessionKind.Forward,
                            onClick = { onStateChange(state.copy(kind = SessionKind.Forward)) },
                            label = { Text(stringResource(R.string.session_type_forward)) }
                        )
                    }
                    DevicePathPicker(
                        label = stringResource(R.string.field_device_path),
                        selectedPath = state.devicePath,
                        onSelected = { onStateChange(state.copy(devicePath = it)) }
                    )
                    BaudRatePicker(
                        label = stringResource(R.string.field_baud_rate),
                        selectedRate = state.baudRate,
                        commonRates = commonBaudRates,
                        onSelected = { onStateChange(state.copy(baudRate = it)) },
                        onRemember = onRememberBaudRate
                    )
                    if (state.kind == SessionKind.Forward) {
                        DevicePathPicker(
                            label = stringResource(R.string.field_target_device_path),
                            selectedPath = state.targetPath,
                            onSelected = { onStateChange(state.copy(targetPath = it)) }
                        )
                        BaudRatePicker(
                            label = stringResource(R.string.field_target_baud_rate),
                            selectedRate = state.targetBaudRate,
                            commonRates = commonBaudRates,
                            onSelected = { onStateChange(state.copy(targetBaudRate = it)) },
                            onRemember = onRememberBaudRate
                        )
                        val bidirectionalLabel = stringResource(R.string.forward_direction_bidirectional)
                        val primaryToSecondaryLabel = stringResource(R.string.forward_direction_primary_to_secondary)
                        val secondaryToPrimaryLabel = stringResource(R.string.forward_direction_secondary_to_primary)
                        SerialChoiceRow(
                            label = stringResource(R.string.field_forward_direction),
                            options = listOf(bidirectionalLabel, primaryToSecondaryLabel, secondaryToPrimaryLabel),
                            selected = when (state.forwardDirection) {
                                ForwardDirection.BIDIRECTIONAL -> bidirectionalLabel
                                ForwardDirection.PRIMARY_TO_SECONDARY -> primaryToSecondaryLabel
                                ForwardDirection.SECONDARY_TO_PRIMARY -> secondaryToPrimaryLabel
                            },
                            onSelected = { value ->
                                onStateChange(
                                    state.copy(
                                        forwardDirection = when (value) {
                                            primaryToSecondaryLabel -> ForwardDirection.PRIMARY_TO_SECONDARY
                                            secondaryToPrimaryLabel -> ForwardDirection.SECONDARY_TO_PRIMARY
                                            else -> ForwardDirection.BIDIRECTIONAL
                                        }
                                    )
                                )
                            }
                        )
                    }
                    SerialFormatSummary(dataBits = state.dataBits, parity = state.parity, stopBits = state.stopBits)
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth().verticalScroll(advancedPageScrollState)) {
                    SerialAdvancedFields(
                        dataBits = state.dataBits,
                        parity = state.parity,
                        stopBits = state.stopBits,
                        flowControl = state.flowControl,
                        lineEnding = state.lineEnding,
                        autoReconnect = state.autoReconnect,
                        openAfterCreate = state.openAfterCreate,
                        onDataBitsChange = { onStateChange(state.copy(dataBits = it)) },
                        onParityChange = { onStateChange(state.copy(parity = it)) },
                        onStopBitsChange = { onStateChange(state.copy(stopBits = it)) },
                        onFlowControlChange = { onStateChange(state.copy(flowControl = it)) },
                        onLineEndingChange = { onStateChange(state.copy(lineEnding = it)) },
                        onAutoReconnectChange = { onStateChange(state.copy(autoReconnect = it)) },
                        onOpenAfterCreateChange = { onStateChange(state.copy(openAfterCreate = it)) }
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPrimaryAction, modifier = Modifier.weight(1f)) { Text(primaryAction) }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddSessionSheetPreview() {
    AddSessionSheet(onDismiss = {})
}
