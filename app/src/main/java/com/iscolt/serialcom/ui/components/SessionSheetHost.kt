package com.iscolt.serialcom.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.model.SheetType
import com.iscolt.serialcom.ui.sheets.AddSessionSheet
import com.iscolt.serialcom.ui.sheets.NewSessionDraft
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import com.iscolt.serialcom.ui.sheets.SessionSettingsSheet
import com.iscolt.serialcom.ui.state.SessionEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionSheetHost(
    sheet: SheetType,
    selectedSession: SessionItem?,
    selectedSettings: SessionSerialSettings?,
    pendingDeleteEntry: SessionEntry?,
    commonBaudRates: List<String>,
    onRememberBaudRate: (String) -> Unit,
    onDismissSheet: () -> Unit,
    onCreateSession: (NewSessionDraft) -> Unit,
    onSaveSession: (SessionSerialSettings) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: (Int) -> Unit
) {
    if (sheet == SheetType.AddSession) {
        ModalBottomSheet(
            onDismissRequest = onDismissSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            AddSessionSheet(
                onDismiss = onDismissSheet,
                commonBaudRates = commonBaudRates,
                onRememberBaudRate = onRememberBaudRate,
                onCreate = onCreateSession
            )
        }
    }

    if (sheet == SheetType.SessionSettings && selectedSession != null && selectedSettings != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            SessionSettingsSheet(
                session = selectedSession,
                initialSettings = selectedSettings,
                onDismiss = onDismissSheet,
                commonBaudRates = commonBaudRates,
                onRememberBaudRate = onRememberBaudRate,
                onSave = onSaveSession
            )
        }
    }

    pendingDeleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text(stringResource(R.string.delete_session)) },
            text = {
                Text(
                    stringResource(
                        R.string.delete_session_confirmation,
                        entry.item.displaySubtitle ?: stringResource(entry.item.subtitleResId)
                    )
                )
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                TextButton(onClick = { onConfirmDelete(entry.storageIndex) }) {
                    Text(stringResource(R.string.action_delete))
                }
            }
        )
    }
}
