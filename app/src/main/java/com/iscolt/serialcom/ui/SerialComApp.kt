package com.iscolt.serialcom.ui

import android.app.Activity
import android.view.RoundedCorner
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.iscolt.serialcom.R
import com.iscolt.serialcom.data.AppSettingsStore
import com.iscolt.serialcom.data.AppLanguage
import com.iscolt.serialcom.data.AppLocale
import com.iscolt.serialcom.data.SessionSettingsStore
import com.iscolt.serialcom.model.AppScreen
import com.iscolt.serialcom.model.SheetType
import com.iscolt.serialcom.model.SessionItem
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.serial.SerialSessionManager
import com.iscolt.serialcom.service.SerialService
import com.iscolt.serialcom.ui.components.AppDrawerItem
import com.iscolt.serialcom.ui.components.SerialStatusDot
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import com.iscolt.serialcom.ui.focus.dismissFocusAndKeyboard
import com.iscolt.serialcom.ui.components.AppDrawerSessionItem
import com.iscolt.serialcom.ui.components.SessionName
import com.iscolt.serialcom.ui.screens.EmptySessionsScreen
import com.iscolt.serialcom.ui.screens.SettingsPage
import com.iscolt.serialcom.ui.screens.TerminalScreen
import com.iscolt.serialcom.ui.sheets.AddSessionSheet
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import com.iscolt.serialcom.ui.sheets.SessionSettingsSheet
import com.iscolt.serialcom.ui.sheets.toPrimaryConfig
import com.iscolt.serialcom.ui.sheets.toSecondaryConfig
import kotlinx.coroutines.launch

private data class SessionEntry(
    val storageIndex: Int,
    val item: SessionItem
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun SerialComApp() {
    val context = LocalContext.current
    val appVersion = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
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
    val defaultCommonBaudRates = listOf(
        stringResource(R.string.baud_rate_9600),
        stringResource(R.string.baud_rate_115200),
        stringResource(R.string.baud_rate_921600)
    )
    val storedRecords = remember(context) { settingsStore.loadSessionRecords() }

    var screen by rememberSaveable { mutableStateOf(AppScreen.Sessions) }
    var selectedSessionIndex by rememberSaveable {
        mutableIntStateOf(storedRecords.firstOrNull()?.index ?: -1)
    }
    var pendingDeleteIndex by remember { mutableStateOf<Int?>(null) }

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
        mutableStateOf(
            storedRecords.map { record ->
                SessionEntry(record.index, sessionItem(record.kind, record.settings))
            }
        )
    }
    var sheet by remember { mutableStateOf(SheetType.None) }
    var sessionSettings by remember(storedRecords) {
        mutableStateOf(storedRecords.associate { it.index to it.settings })
    }
    var showTimestamp by rememberSaveable { mutableStateOf(appSettingsStore.loadShowTimestamp()) }
    var showFullTimestamp by rememberSaveable { mutableStateOf(appSettingsStore.loadShowFullTimestamp()) }
    var appLanguage by rememberSaveable { mutableStateOf(appSettingsStore.loadLanguage()) }
    var commonBaudRates by remember(context) {
        mutableStateOf(appSettingsStore.loadCommonBaudRates(defaultCommonBaudRates))
    }
    val scope = rememberCoroutineScope()
    val serialManager = remember { SerialSessionManager.shared }
    val runtimeStates by serialManager.states.collectAsState()
    val selectedEntry = sessions.firstOrNull { it.storageIndex == selectedSessionIndex }
        ?: sessions.firstOrNull()
    val activeSessionIndex = selectedEntry?.storageIndex ?: -1
    val selectedSession = selectedEntry?.item
    val selectedRuntime = if (selectedEntry != null) {
        runtimeStates[activeSessionIndex] ?: com.iscolt.serialcom.serial.SerialRuntimeState()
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
        sessionSettings[activeSessionIndex]
            ?: settingsStore.load(activeSessionIndex)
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
        val screenCornerRadius = remember(view, density) {
            val insets = view.rootWindowInsets
            val radiusPx = maxOf(
                insets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius ?: 0,
                insets?.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT)?.radius ?: 0,
                insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius ?: 0,
                insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.radius ?: 0
            )
            if (radiusPx > 0) {
                with(density) { radiusPx.toDp() }
            } else {
                32.dp
            }
        }
        val mainContentShape = RoundedCornerShape(
            topStart = screenCornerRadius,
            bottomStart = screenCornerRadius
        )
        fun settleDrawer() {
            animateDrawerTo(
                if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f
            )
        }

        val mainContentSwipeModifier = if (screen == AppScreen.Sessions) {
            Modifier.pointerInput(drawerWidthPx) {
                var rightSwipeDismissed = false
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount ->
                        if (dragAmount > 0f && !rightSwipeDismissed) {
                            dismissInput()
                            rightSwipeDismissed = true
                        }
                        drawerOffsetPx = (drawerOffsetPx + dragAmount)
                            .coerceIn(0f, drawerWidthPx)
                    },
                    onDragEnd = {
                        rightSwipeDismissed = false
                        settleDrawer()
                    },
                    onDragCancel = {
                        rightSwipeDismissed = false
                        settleDrawer()
                    }
                )
            }
        } else {
            Modifier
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
                .clip(mainContentShape)
                .then(mainContentSwipeModifier)
        ) {
            if (screen == AppScreen.Settings) {
                SettingsPage(
                    onBack = {
                        dismissInput()
                        screen = AppScreen.Sessions
                    },
                    showTimestamp = showTimestamp,
                    onShowTimestampChange = {
                        showTimestamp = it
                        appSettingsStore.saveShowTimestamp(it)
                    },
                    showFullTimestamp = showFullTimestamp,
                    onShowFullTimestampChange = {
                        showFullTimestamp = it
                        appSettingsStore.saveShowFullTimestamp(it)
                    },
                    appLanguage = appLanguage,
                    onAppLanguageChange = {
                        appLanguage = it
                        appSettingsStore.saveLanguage(it)
                        AppLocale.apply(context, it)
                        (context as? Activity)?.recreate()
                    },
                    commonBaudRates = commonBaudRates,
                    onCommonBaudRatesChange = {
                        commonBaudRates = appSettingsStore.saveCommonBaudRates(it)
                    }
                )
            } else {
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
                                    Text(stringResource(R.string.nav_sessions), fontWeight = FontWeight.Bold)
                                }
                            },
                            actions = {
                                if (selectedSession != null && selectedSettings != null) {
                                    IconButton(onClick = {
                                        dismissInput()
                                        if (selectedRuntime.isRunning) {
                                            serialManager.close(activeSessionIndex)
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
                                                    activeSessionIndex,
                                                    primary,
                                                    secondary,
                                                    settings.forwardDirection
                                                )
                                            }.onFailure { error ->
                                                serialManager.reportError(activeSessionIndex, error)
                                            }
                                        }
                                    }) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_power),
                                            contentDescription = stringResource(
                                                if (selectedRuntime.isRunning) R.string.close_serial_icon_description
                                                else R.string.open_serial_icon_description
                                            ),
                                            tint = if (selectedRuntime.isRunning) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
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
                        )
                    }
                ) { innerPadding ->
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        val expanded = maxWidth >= 600.dp
                        if (selectedSession == null) {
                            EmptySessionsScreen(onAddSession = { sheet = SheetType.AddSession })
                        } else if (selectedSettings != null) {
                            val settings = selectedSettings
                            TerminalScreen(
                                session = selectedSession,
                                sessionIndex = activeSessionIndex,
                                expanded = expanded,
                                showTimestamp = showTimestamp,
                                showFullTimestamp = showFullTimestamp,
                                runtime = selectedRuntime,
                                devicePaths = listOfNotNull(
                                    settings.devicePath,
                                    settings.targetPath.takeIf {
                                        selectedSession.kind == SessionKind.Forward && it.isNotBlank()
                                    }
                                ),
                                onSend = { text, sendMode, targetPath ->
                                    val lineEnding = when (settings.lineEnding) {
                                        lineEndingLf -> "\n"
                                        lineEndingCrlf -> "\r\n"
                                        else -> ""
                                    }
                                    serialManager.send(activeSessionIndex, text, sendMode, lineEnding, targetPath)
                                },
                                onClearLog = { serialManager.clearLog(activeSessionIndex) },
                                onRetry = {
                                    runCatching {
                                        SerialService.start(context)
                                        serialManager.open(
                                            activeSessionIndex,
                                            settings.toPrimaryConfig(context.resources),
                                            if (selectedSession.kind == SessionKind.Forward) {
                                                settings.toSecondaryConfig(context.resources)
                                            } else {
                                                null
                                            },
                                            settings.forwardDirection
                                        )
                                    }.onFailure { error ->
                                        serialManager.reportError(activeSessionIndex, error)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }


        if (drawerProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = mainOffset)
                    .clip(mainContentShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.04f)
                            ),
                            startX = 0f,
                            endX = with(density) { 24.dp.toPx() }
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
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    stringResource(R.string.app_version, appVersion),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            HorizontalDivider()
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(
                    items = sessions,
                    key = { it.storageIndex }
                ) { entry ->
                    AppDrawerSessionItem(
                        session = entry.item,
                        selected = screen == AppScreen.Sessions && activeSessionIndex == entry.storageIndex,
                        state = runtimeStates[entry.storageIndex]?.state
                            ?: com.iscolt.serialcom.serial.SerialSessionState.STOPPED,
                        onClick = {
                            selectedSessionIndex = entry.storageIndex
                            screen = AppScreen.Sessions
                            animateDrawerTo(0f)
                        },
                        onDelete = { pendingDeleteIndex = entry.storageIndex }
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(top = 12.dp))
            AppDrawerItem(
                label = stringResource(R.string.nav_settings),
                selected = false,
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
                commonBaudRates = commonBaudRates,
                onRememberBaudRate = { rate ->
                    commonBaudRates = appSettingsStore.saveCommonBaudRates(commonBaudRates + rate)
                },
                onCreate = { draft ->
                    val nextIndex = (sessions.maxOfOrNull { it.storageIndex } ?: -1) + 1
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
                    sessions = sessions + SessionEntry(nextIndex, sessionItem(draft.kind, newSettings))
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
                commonBaudRates = commonBaudRates,
                onRememberBaudRate = { rate ->
                    commonBaudRates = appSettingsStore.saveCommonBaudRates(commonBaudRates + rate)
                },
                onSave = { settings ->
                    sessionSettings = sessionSettings + (activeSessionIndex to settings)
                    sessions = sessions.map { entry ->
                        if (entry.storageIndex == activeSessionIndex) {
                            entry.copy(item = sessionItem(selectedSession.kind, settings))
                        } else {
                            entry
                        }
                    }
                    settingsStore.saveSession(activeSessionIndex, selectedSession.kind, settings)
                    sheet = SheetType.None
                }
            )
        }
    }

    pendingDeleteIndex?.let { deleteIndex ->
        val entry = sessions.firstOrNull { it.storageIndex == deleteIndex }
        if (entry != null) {
            AlertDialog(
                onDismissRequest = { pendingDeleteIndex = null },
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
                    TextButton(onClick = { pendingDeleteIndex = null }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val deletedPosition = sessions.indexOfFirst { it.storageIndex == deleteIndex }
                        val deletingLastSession = sessions.size <= 1
                        val nextSelected = when {
                            deletingLastSession -> -1
                            selectedSessionIndex != deleteIndex -> selectedSessionIndex
                            deletedPosition < sessions.lastIndex -> sessions[deletedPosition + 1].storageIndex
                            else -> sessions[deletedPosition - 1].storageIndex
                        }
                        serialManager.remove(deleteIndex)
                        settingsStore.delete(deleteIndex)
                        sessionSettings = sessionSettings - deleteIndex
                        sessions = sessions.filterNot { it.storageIndex == deleteIndex }
                        selectedSessionIndex = nextSelected
                        if (selectedSessionIndex == -1) {
                            screen = AppScreen.Sessions
                        }
                        if (deletingLastSession) {
                            animateDrawerTo(0f)
                        }
                        pendingDeleteIndex = null
                    }) {
                        Text(stringResource(R.string.action_delete))
                    }
                }
            )
        }
    }
}
