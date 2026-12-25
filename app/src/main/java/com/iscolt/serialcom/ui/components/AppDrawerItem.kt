package com.iscolt.serialcom.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.previewSessions

@Composable
fun AppDrawerItem(
    label: String,
    selected: Boolean,
    icon: Painter? = null,
    iconContentDescription: String? = null,
    onClick: () -> Unit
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
                if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface) else BorderStroke(0.dp, Color.Transparent),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
    onClick: () -> Unit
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
                if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface) else BorderStroke(0.dp, Color.Transparent),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SessionHeader(
            session = session,
            fontWeight = FontWeight.Medium
        )
    }
}



@Composable
fun SessionHeader(
    session: SessionItem,
    fontWeight: FontWeight? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier
                .padding(end = 14.dp)
                .size(9.dp)
                .background(
                    if (session.connected) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline,
                    CircleShape
                )
        )
        SessionName(session = session, fontWeight = fontWeight)
    }
}

@Composable
fun SessionName(
    session: SessionItem,
    fontWeight: FontWeight? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(session.nameResId),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = fontWeight
        )
        if (session.targetNameResId != null) {
            Text(stringResource(R.string.connection_forward_icon))
            Text(stringResource(session.targetNameResId))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionNamePreview() {
    SessionName(session = previewSessions[2])
}
