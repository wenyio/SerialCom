package com.iscolt.serialcom.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.iscolt.serialcom.R
import com.iscolt.serialcom.model.AppScreen
import com.iscolt.serialcom.model.SheetType
import com.iscolt.serialcom.model.previewSessions
import com.iscolt.serialcom.ui.components.AppDrawerItem
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import com.iscolt.serialcom.ui.focus.dismissFocusAndKeyboard
import com.iscolt.serialcom.ui.components.AppDrawerSessionItem
import com.iscolt.serialcom.ui.components.SessionName
import com.iscolt.serialcom.ui.screens.SettingsScreen
import com.iscolt.serialcom.ui.screens.TerminalScreen
import com.iscolt.serialcom.ui.sheets.AddSessionSheet
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import com.iscolt.serialcom.ui.sheets.SessionSettingsSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun SerialComApp() {
    var screen by rememberSaveable { mutableStateOf(AppScreen.Sessions) }
    var selectedSessionIndex by rememberSaveable { mutableIntStateOf(0) }
    var sheet by remember { mutableStateOf(SheetType.None) }
    var sessionSettings by remember { mutableStateOf<Map<Int, SessionSerialSettings>>(emptyMap()) }
    var showTimestamp by rememberSaveable { mutableStateOf(false) }
    var showFullTimestamp by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val drawerAnimation = remember { Animatable(0f) }
    var drawerOffsetPx by remember { mutableFloatStateOf(0f) }
    val selectedSession = previewSessions[selectedSessionIndex]
    val selectedSettings = sessionSettings[selectedSessionIndex] ?: SessionSerialSettings(
        devicePath = stringResource(selectedSession.subtitleResId),
        baudRate = stringResource(
            if (selectedSession.configResId == R.string.config_921600_8n1) {
                R.string.baud_rate_921600
            } else {
                R.string.baud_rate_115200
            }
        ),
        dataBits = stringResource(R.string.data_bits_8),
        parity = stringResource(R.string.parity_none),
        stopBits = stringResource(R.string.stop_bits_1),
        flowControl = stringResource(R.string.flow_control_none)
    )
    fun dismissInput() {
        dismissFocusAndKeyboard(focusManager, keyboardController, view)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .clearFocusAndHideKeyboardOnTap()
    ) {
        val drawerWidth = minOf(maxWidth * 0.82f, 400.dp)
        val density = LocalDensity.current
        val drawerWidthPx = with(density) { drawerWidth.toPx() }
        val mainOffset = with(density) { drawerOffsetPx.toDp() }
        val drawerOffset = mainOffset - drawerWidth
        val drawerProgress = if (drawerWidthPx > 0f) {
            (drawerOffsetPx / drawerWidthPx).coerceIn(0f, 1f)
        } else {
            0f
        }
        val cornerRadius = 32.dp * drawerProgress

        fun animateDrawerTo(targetOffsetPx: Float) {
            scope.launch {
                drawerAnimation.stop()
                drawerAnimation.snapTo(drawerOffsetPx)
                drawerAnimation.animateTo(
                    targetValue = targetOffsetPx,
                    animationSpec = tween(durationMillis = 220),
                    block = { drawerOffsetPx = value }
                )
            }
        }



        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = mainOffset)
                .clip(
                    RoundedCornerShape(
                        topStart = cornerRadius,
                        bottomStart = cornerRadius
                    )
                )
                .pointerInput(drawerWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            drawerOffsetPx = (drawerOffsetPx + dragAmount)
                                .coerceIn(0f, drawerWidthPx)
                        },
                        onDragEnd = {
                            animateDrawerTo(
                                if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
                            )
                        },
                        onDragCancel = {
                            animateDrawerTo(
                                if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
                            )
                        }
                    )
                }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = {
                                dismissInput()
                                animateDrawerTo(drawerWidthPx)
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_menu),
                                    contentDescription = stringResource(R.string.menu_icon_description)
                                )
                            }
                        },
                        title = {
                            if (screen == AppScreen.Sessions) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .background(
                                                if (selectedSession.connected) Color(0xFF2E7D32)
                                                else MaterialTheme.colorScheme.outline,
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    SessionName(
                                        session = selectedSession,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Text(stringResource(R.string.nav_settings), fontWeight = FontWeight.Bold)
                            }
                        },
                        actions = {
                            if (screen == AppScreen.Sessions) {
                                IconButton(onClick = {
                                    dismissInput()
                                    sheet = SheetType.SessionSettings
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_settings),
                                        contentDescription = stringResource(R.string.settings_icon_description)
                                    )
                                }
                                IconButton(onClick = {
                                    dismissInput()
                                    sheet = SheetType.AddSession
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_add),
                                        contentDescription = stringResource(R.string.add_session_icon_description)
                                    )
                                }
                            }
                        }
                    )
                }
            ) { innerPadding ->
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val expanded = maxWidth >= 600.dp
                    when (screen) {
                        AppScreen.Sessions -> TerminalScreen(
                            session = selectedSession,
                            expanded = expanded,
                            showTimestamp = showTimestamp,
                            showFullTimestamp = showFullTimestamp
                        )
                        AppScreen.Settings -> SettingsScreen(
                            showTimestamp = showTimestamp,
                            onShowTimestampChange = {
                                showTimestamp = it
                                if (!it) {
                                    showFullTimestamp = false
                                }
                            },
                            showFullTimestamp = showFullTimestamp,
                            onShowFullTimestampChange = { showFullTimestamp = it }
                        )
                    }
                }
            }
        }


        if (drawerProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = mainOffset)
                    .pointerInput(drawerWidthPx) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                drawerOffsetPx = (drawerOffsetPx + dragAmount)
                                    .coerceIn(0f, drawerWidthPx)
                            },
                            onDragEnd = {
                                animateDrawerTo(
                                    if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
                                )
                            },
                            onDragCancel = {
                                animateDrawerTo(
                                    if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
                                )
                            }
                        )
                    }
                    .clickable {
                        dismissInput()
                        animateDrawerTo(0f)
                    }
                    .zIndex(1f)
            )
        }

        Box(
            modifier = Modifier
                .width(drawerWidth)
                .fillMaxHeight()
                .offset(x = drawerOffset)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RectangleShape
                )
                .pointerInput(drawerWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            drawerOffsetPx = (drawerOffsetPx + dragAmount)
                                .coerceIn(0f, drawerWidthPx)
                        },
                        onDragEnd = {
                            animateDrawerTo(
                                if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
                            )
                        },
                        onDragCancel = {
                            animateDrawerTo(
                                if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
                            )
                        }
                    )
                }
                .zIndex(2f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(stringResource(R.string.drawer_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    itemsIndexed(previewSessions) { index, session ->
                        AppDrawerSessionItem(
                            session = session,
                            selected = screen == AppScreen.Sessions && selectedSessionIndex == index,
                            onClick = {
                                selectedSessionIndex = index
                                screen = AppScreen.Sessions
                                animateDrawerTo(0f)
                            }
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(top = 12.dp))
                AppDrawerItem(
                    label = stringResource(R.string.nav_settings),
                    selected = screen == AppScreen.Settings,
                    icon = painterResource(R.drawable.ic_settings),
                    iconContentDescription = stringResource(R.string.settings_icon_description),
                    onClick = {
                        screen = AppScreen.Settings
                        animateDrawerTo(0f)
                    }
                )
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    }

    if (sheet == SheetType.AddSession) {
        ModalBottomSheet(
            onDismissRequest = { sheet = SheetType.None },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            AddSessionSheet(onDismiss = { sheet = SheetType.None })
        }
    }
    if (sheet == SheetType.SessionSettings) {
        ModalBottomSheet(
            onDismissRequest = { sheet = SheetType.None },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            SessionSettingsSheet(
                session = selectedSession,
                initialSettings = selectedSettings,
                onDismiss = { sheet = SheetType.None },
                onSave = { settings ->
                    sessionSettings = sessionSettings + (selectedSessionIndex to settings)
                    sheet = SheetType.None
                }
            )
        }
    }
}
