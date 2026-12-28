package com.iscolt.serialcom.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.graphics.Color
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.iscolt.serialcom.R
import com.iscolt.serialcom.data.AppSettingsStore
import com.iscolt.serialcom.data.SessionSettingsStore
import com.iscolt.serialcom.model.AppScreen
import com.iscolt.serialcom.model.SheetType
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.serial.SerialSessionState
import com.iscolt.serialcom.serial.SerialSessionManager
import com.iscolt.serialcom.service.SerialService
import com.iscolt.serialcom.ui.components.AppDrawerItem
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import com.iscolt.serialcom.ui.focus.dismissFocusAndKeyboard
import com.iscolt.serialcom.ui.components.AppDrawerSessionItem
import com.iscolt.serialcom.ui.components.SessionName
import com.iscolt.serialcom.ui.screens.EmptySessionsScreen
import com.iscolt.serialcom.ui.screens.SettingsScreen
import com.iscolt.serialcom.ui.screens.TerminalScreen
import com.iscolt.serialcom.ui.sheets.AddSessionSheet
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import com.iscolt.serialcom.ui.sheets.SessionSettingsSheet
import com.iscolt.serialcom.ui.sheets.toPrimaryConfig
import com.iscolt.serialcom.ui.sheets.toSecondaryConfig
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun SerialComApp() {
    val context = LocalContext.current
    val appSettingsStore = remember(context) { AppSettingsStore(context) }
    val settingsStore = remember(context) { SessionSettingsStore(context) }
    val lineEndingLf = stringResource(R.string.line_ending_lf)
    val lineEndingCrlf = stringResource(R.string.line_ending_crlf)
    val forwardPathTemplate = stringResource(R.string.forward_path_format)
    val forwardConfigLabel = stringResource(R.string.config_bidirectional_forward)
    val serialConfigTemplate = stringResource(R.string.serial_config_format)
    val parityEvenLabel = stringResource(R.string.parity_even)
    val parityOddLabel = stringResource(R.string.parity_odd)
    val parityNoneSymbol = stringResource(R.string.parity_symbol_none)
    val parityEvenSymbol = stringResource(R.string.parity_symbol_even)
    val parityOddSymbol = stringResource(R.string.parity_symbol_odd)
    val storedRecords = remember(context) { settingsStore.loadSessionRecords() }

    var screen by rememberSaveable { mutableStateOf(AppScreen.Sessions) }
    var selectedSessionIndex by rememberSaveable { mutableIntStateOf(0) }

    fun sessionItem(kind: SessionKind, settings: SessionSerialSettings): SessionItem {
        val subtitle = if (kind == SessionKind.Forward) {
            forwardPathTemplate.format(settings.devicePath, settings.targetPath)
        } else {
            settings.devicePath
        }
        val config = if (kind == SessionKind.Forward) {
            forwardConfigLabel
        } else {
            serialConfigTemplate.format(
                settings.baudRate,
                settings.dataBits,
                when (settings.parity) {
                    parityEvenLabel -> parityEvenSymbol
                    parityOddLabel -> parityOddSymbol
                    else -> parityNoneSymbol
                },
                settings.stopBits
            )
        }
        return SessionItem(
            nameResId = R.string.app_name,
            subtitleResId = R.string.default_device_path,
            configResId = R.string.config_115200_8n1,
            statusResId = R.string.status_not_open,
            rxResId = R.string.sample_zero_bytes,
            txResId = R.string.sample_zero_bytes,
            connected = false,
            kind = kind,
            displaySubtitle = subtitle,
            displayConfig = config
        )
    }

    var sessions by remember(storedRecords) {
        mutableStateOf(storedRecords.map { sessionItem(it.kind, it.settings) })
    }
    var sheet by remember { mutableStateOf(SheetType.None) }
    var sessionSettings by remember(storedRecords) {
        mutableStateOf(storedRecords.associate { it.index to it.settings })
    }
    var showTimestamp by rememberSaveable { mutableStateOf(appSettingsStore.loadShowTimestamp()) }
    var showFullTimestamp by rememberSaveable { mutableStateOf(appSettingsStore.loadShowFullTimestamp()) }
    val scope = rememberCoroutineScope()
    val serialManager = remember { SerialSessionManager.shared }
    val runtimeStates by serialManager.states.collectAsState()
    val selectedSession = sessions.getOrNull(selectedSessionIndex)
    val selectedRuntime = if (selectedSession != null) {
        runtimeStates[selectedSessionIndex] ?: com.iscolt.serialcom.serial.SerialRuntimeState()
    } else {
        com.iscolt.serialcom.serial.SerialRuntimeState()
    }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val drawerAnimation = remember { Animatable(0f) }
    var drawerOffsetPx by remember { mutableFloatStateOf(0f) }
    val selectedSettings = if (selectedSession == null) {
        null
    } else {
        sessionSettings[selectedSessionIndex]
            ?: settingsStore.load(selectedSessionIndex)
            ?: SessionSerialSettings(
                devicePath = stringResource(
                    if (selectedSession.kind == SessionKind.Forward) {
                        R.string.path_tty_gs0
                    } else {
                        selectedSession.subtitleResId
                    }
                ),
                baudRate = stringResource(R.string.baud_rate_115200),
                dataBits = stringResource(R.string.data_bits_8),
                parity = stringResource(R.string.parity_none),
                stopBits = stringResource(R.string.stop_bits_1),
                flowControl = stringResource(R.string.flow_control_none),
                targetPath = if (selectedSession.kind == SessionKind.Forward) {
                    stringResource(R.string.path_tty_s1)
                } else {
                    ""
                },
                targetBaudRate = stringResource(R.string.baud_rate_115200),
                lineEnding = stringResource(R.string.line_ending_none)
            )
    }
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
        fun settleDrawer() {
            animateDrawerTo(
                if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
            )
        }

        BackHandler(enabled = drawerProgress > 0f) {
            dismissInput()
            animateDrawerTo(0f)
        }
        BackHandler(enabled = screen == AppScreen.Settings && drawerProgress == 0f) {
            screen = AppScreen.Sessions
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
                        onHorizontalDrag = { _, dragAmount ->
                            drawerOffsetPx = (drawerOffsetPx + dragAmount)
                                .coerceIn(0f, drawerWidthPx)
                        },
                        onDragEnd = {
                            settleDrawer()
                        },
                        onDragCancel = {
                            settleDrawer()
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
                            if (screen == AppScreen.Sessions && selectedSession != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .background(
                                                when (selectedRuntime.state) {
                                                    SerialSessionState.RUNNING -> Color(0xFF2E7D32)
                                                    SerialSessionState.ERROR,
                                                    SerialSessionState.DISCONNECTED -> MaterialTheme.colorScheme.error
                                                    else -> MaterialTheme.colorScheme.outline
                                                },
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    SessionName(
                                        session = selectedSession,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (screen == AppScreen.Sessions) {
                                Text(stringResource(R.string.nav_sessions), fontWeight = FontWeight.Bold)
                            } else {
                                Text(stringResource(R.string.nav_settings), fontWeight = FontWeight.Bold)
                            }
                        },
                        actions = {
                            if (screen == AppScreen.Sessions) {
                                if (selectedSession != null && selectedSettings != null) {
                                    IconButton(onClick = {
                                        dismissInput()
                                        if (selectedRuntime.isRunning) {
                                            serialManager.close(selectedSessionIndex)
                                        } else {
                                            val settings = selectedSettings
                                            runCatching {
                                                val primary = settings.toPrimaryConfig(context.resources)
                                                val secondary = if (selectedSession.kind == SessionKind.Forward) {
                                                    settings.toSecondaryConfig(context.resources)
                                                } else {
                                                    null
                                                }
                                                SerialService.start(context)
                                                serialManager.open(
                                                    selectedSessionIndex,
                                                    primary,
                                                    secondary,
                                                    settings.forwardDirection
                                                )
                                            }.onFailure { error ->
                                                serialManager.reportError(selectedSessionIndex, error)
                                            }
                                        }
                                    }) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_power),
                                            contentDescription = stringResource(
                                                if (selectedRuntime.isRunning) R.string.close_serial_icon_description
                                                else R.string.open_serial_icon_description
                                            )
                                        )
                                    }
                                    IconButton(onClick = {
                                        dismissInput()
                                        sheet = SheetType.SessionSettings
                                    }) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_edit),
                                            contentDescription = stringResource(R.string.edit_session_icon_description)
                                        )
                                    }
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
                        AppScreen.Sessions -> if (selectedSession == null) {
                            EmptySessionsScreen(onAddSession = { sheet = SheetType.AddSession })
                        } else if (selectedSettings != null) {
                            val settings = selectedSettings
                            TerminalScreen(
                                session = selectedSession,
                                expanded = expanded,
                                showTimestamp = showTimestamp,
                                showFullTimestamp = showFullTimestamp,
                                runtime = selectedRuntime,
                                onSend = { text ->
                                    val lineEnding = when (settings.lineEnding) {
                                        lineEndingLf -> "\n"
                                        lineEndingCrlf -> "\r\n"
                                        else -> ""
                                    }
                                    serialManager.sendText(selectedSessionIndex, text, lineEnding)
                                },
                                onClearLog = { serialManager.clearLog(selectedSessionIndex) }
                            )
                        }
                        AppScreen.Settings -> SettingsScreen(
                            showTimestamp = showTimestamp,
                            onShowTimestampChange = {
                                showTimestamp = it
                                appSettingsStore.saveShowTimestamp(it)
                            },
                            showFullTimestamp = showFullTimestamp,
                            onShowFullTimestampChange = {
                                showFullTimestamp = it
                                appSettingsStore.saveShowFullTimestamp(it)
                            }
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
                                settleDrawer()
                            },
                            onDragCancel = {
                                settleDrawer()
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

        Column(
            modifier = Modifier
                .width(drawerWidth)
                .fillMaxHeight()
                .offset(x = drawerOffset)
                .background(MaterialTheme.colorScheme.surface)
                .pointerInput(drawerWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            drawerOffsetPx = (drawerOffsetPx + dragAmount)
                                .coerceIn(0f, drawerWidthPx)
                        },
                        onDragEnd = { settleDrawer() },
                        onDragCancel = { settleDrawer() }
                    )
                }
                .zIndex(2f)
        ) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    stringResource(R.string.drawer_description),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalDivider()
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                itemsIndexed(sessions) { index, session ->
                    AppDrawerSessionItem(
                        session = session,
                        selected = screen == AppScreen.Sessions && selectedSessionIndex == index,
                        connected = runtimeStates[index]?.isRunning == true,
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

    if (sheet == SheetType.AddSession) {
        ModalBottomSheet(
            onDismissRequest = { sheet = SheetType.None },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            AddSessionSheet(
                onDismiss = { sheet = SheetType.None },
                onCreate = { draft ->
                    val nextIndex = sessions.size
                    val newSettings = SessionSerialSettings(
                        devicePath = draft.devicePath,
                        baudRate = draft.baudRate,
                        dataBits = draft.dataBits,
                        parity = draft.parity,
                        stopBits = draft.stopBits,
                        flowControl = draft.flowControl,
                        targetPath = draft.targetPath,
                        targetBaudRate = draft.targetBaudRate,
                        lineEnding = draft.lineEnding,
                        forwardDirection = draft.forwardDirection
                    )
                    sessions = sessions + sessionItem(draft.kind, newSettings)
                    sessionSettings = sessionSettings + (nextIndex to newSettings)
                    settingsStore.saveSession(nextIndex, draft.kind, newSettings)
                    selectedSessionIndex = nextIndex
                    if (draft.openAfterCreate) {
                        runCatching {
                            SerialService.start(context)
                            serialManager.open(
                                nextIndex,
                                newSettings.toPrimaryConfig(context.resources),
                                if (draft.kind == SessionKind.Forward) {
                                    newSettings.toSecondaryConfig(context.resources)
                                } else {
                                    null
                                },
                                newSettings.forwardDirection
                            )
                        }.onFailure { error -> serialManager.reportError(nextIndex, error) }
                    }
                }
            )
        }
    }
    if (sheet == SheetType.SessionSettings && selectedSession != null && selectedSettings != null) {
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
                    sessions = sessions.mapIndexed { index, session ->
                        if (index == selectedSessionIndex) {
                            sessionItem(selectedSession.kind, settings)
                        } else {
                            session
                        }
                    }
                    settingsStore.saveSession(selectedSessionIndex, selectedSession.kind, settings)
                    sheet = SheetType.None
                }
            )
        }
    }
}
