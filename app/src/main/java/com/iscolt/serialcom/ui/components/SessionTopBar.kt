package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.serial.SerialRuntimeState

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SessionTopBar(
    selectedSession: SessionItem?,
    selectedRuntime: SerialRuntimeState,
    onOpenDrawer: () -> Unit,
    onToggleSerial: () -> Unit,
    onEditSession: () -> Unit,
    onAddSession: () -> Unit,
    menuIcon: Painter,
    powerIcon: Painter,
    editIcon: Painter,
    addIcon: Painter,
    menuDescription: String,
    openDescription: String,
    closeDescription: String,
    editDescription: String,
    addDescription: String
) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(menuIcon, contentDescription = menuDescription)
            }
        },
        title = {
            if (selectedSession != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SerialStatusDot(selectedRuntime.state)
                    Spacer(modifier = Modifier.width(10.dp))
                    SessionName(
                        session = selectedSession,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        compact = true
                    )
                }
            } else {
                androidx.compose.material3.Text(
                    androidx.compose.ui.res.stringResource(R.string.nav_sessions),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        actions = {
            if (selectedSession != null) {
                IconButton(onClick = onToggleSerial) {
                    Icon(
                        powerIcon,
                        contentDescription = if (selectedRuntime.isRunning) closeDescription else openDescription,
                        tint = if (selectedRuntime.isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEditSession) {
                    Icon(editIcon, contentDescription = editDescription)
                }
            }
            IconButton(onClick = onAddSession) {
                Icon(addIcon, contentDescription = addDescription)
            }
        }
    )
}



