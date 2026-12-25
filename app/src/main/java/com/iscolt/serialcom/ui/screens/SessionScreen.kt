package com.iscolt.serialcom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.model.previewSessions
import com.iscolt.serialcom.ui.components.SessionCard
import com.iscolt.serialcom.ui.components.SessionDetail

@Composable
fun SessionScreen(
    expanded: Boolean,
    selectedSessionIndex: Int,
    onSelect: (Int) -> Unit
) {
    if (expanded) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SessionList(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight(),
                selectedSessionIndex = selectedSessionIndex,
                onSelect = onSelect
            )
            SessionDetail(
                session = previewSessions[selectedSessionIndex],
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight()
            )
        }
    } else {
        SessionList(
            modifier = Modifier.fillMaxSize(),
            selectedSessionIndex = selectedSessionIndex,
            onSelect = onSelect
        )
    }
}

@Composable
private fun SessionList(
    modifier: Modifier,
    selectedSessionIndex: Int,
    onSelect: (Int) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(previewSessions) { index, session ->
            SessionCard(
                session = session,
                selected = index == selectedSessionIndex,
                onClick = { onSelect(index) }
            )
        }
    }
}
