package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.model.AppScreen
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.serial.SerialSessionState
import com.iscolt.serialcom.ui.state.SessionEntry

@Composable
fun AppDrawerContent(
    appVersion: String,
    sessions: List<SessionEntry>,
    runtimeStates: Map<Int, SerialRuntimeState>,
    activeSessionIndex: Int,
    screen: AppScreen,
    settingsIcon: Painter,
    settingsIconDescription: String,
    appName: String,
    description: String,
    versionLabel: String,
    settingsLabel: String,
    onSessionSelected: (Int) -> Unit,
    onDeleteSession: (Int) -> Unit,
    onSettingsSelected: () -> Unit,
    closeDrawer: () -> Unit
) {
    Column {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Text(appName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                versionLabel.format(appVersion),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
        HorizontalDivider()
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
            items(sessions, key = { it.storageIndex }) { entry ->
                AppDrawerSessionItem(
                    session = entry.item,
                    selected = screen == AppScreen.Sessions && activeSessionIndex == entry.storageIndex,
                    state = runtimeStates[entry.storageIndex]?.state ?: SerialSessionState.STOPPED,
                    onClick = {
                        onSessionSelected(entry.storageIndex)
                        closeDrawer()
                    },
                    onDelete = { onDeleteSession(entry.storageIndex) }
                )
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 12.dp))
        AppDrawerItem(
            label = settingsLabel,
            selected = false,
            icon = settingsIcon,
            iconContentDescription = settingsIconDescription,
            onClick = {
                onSettingsSelected()
                closeDrawer()
            }
        )
    }
}


