package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.previewSessions
import com.iscolt.serialcom.serial.SerialSessionState

@Composable
private fun DrawerItemSurface(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .background(
                if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                shape
            )
            .border(
                if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface)
                else BorderStroke(0.dp, Color.Transparent),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun AppDrawerItem(
    label: String,
    selected: Boolean,
    icon: Painter? = null,
    iconContentDescription: String? = null,
    onClick: () -> Unit
) {
    DrawerItemSurface(selected = selected, onClick = onClick) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = iconContentDescription,
                modifier = Modifier.padding(end = 18.dp)
            )
        }
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun AppDrawerSessionItem(
    session: SessionItem,
    selected: Boolean,
    state: SerialSessionState = if (session.connected) {
        SerialSessionState.RUNNING
    } else {
        SerialSessionState.STOPPED
    },
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    DrawerItemSurface(selected = selected, onClick = onClick) {
        SessionHeader(
            session = session,
            state = state,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDelete) {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.delete_session_icon_description)
            )
        }
    }
}


@Composable
fun SessionHeader(
    session: SessionItem,
    state: SerialSessionState = if (session.connected) {
        SerialSessionState.RUNNING
    } else {
        SerialSessionState.STOPPED
    },
    fontWeight: FontWeight? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SerialStatusDot(state = state, modifier = Modifier.padding(end = 14.dp))
        SessionName(session = session, fontWeight = fontWeight)
    }
}

@Composable
fun SessionName(
    session: SessionItem,
    fontWeight: FontWeight? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val subtitle = session.displaySubtitle ?: stringResource(session.subtitleResId)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (compact) subtitle.toCompactEndpointLabel() else subtitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = fontWeight,
            maxLines = if (compact) 1 else Int.MAX_VALUE,
            overflow = if (compact) TextOverflow.Ellipsis else TextOverflow.Clip
        )
    }
}

private fun String.toCompactEndpointLabel(): String =
    split("⇄").joinToString(" ⇄ ") { endpoint ->
        endpoint.trim().removePrefix("/dev/")
    }

@Preview(showBackground = true)
@Composable
private fun SessionNamePreview() {
    SessionName(session = previewSessions[2])
}
