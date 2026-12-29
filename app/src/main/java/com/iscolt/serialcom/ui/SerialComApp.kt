package com.iscolt.serialcom.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iscolt.serialcom.R
import com.iscolt.serialcom.data.AppLocale
import com.iscolt.serialcom.data.AppSettingsStore
import com.iscolt.serialcom.data.SessionSettingsStore
import com.iscolt.serialcom.model.AppScreen
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.model.SheetType
import com.iscolt.serialcom.serial.SerialRuntimeState
import com.iscolt.serialcom.serial.SerialSessionManager
import com.iscolt.serialcom.ui.components.AppDrawerContent
import com.iscolt.serialcom.ui.components.AppDrawerLayout
import com.iscolt.serialcom.ui.components.SessionSheetHost
import com.iscolt.serialcom.ui.components.SessionTopBar
import com.iscolt.serialcom.ui.focus.clearFocusAndHideKeyboardOnTap
import com.iscolt.serialcom.ui.focus.dismissFocusAndKeyboard
import com.iscolt.serialcom.ui.screens.EmptySessionsScreen
import com.iscolt.serialcom.ui.screens.SettingsPage
import com.iscolt.serialcom.ui.screens.TerminalScreen
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import com.iscolt.serialcom.ui.sheets.toSerialSettings
import com.iscolt.serialcom.ui.state.SessionEntry
import com.iscolt.serialcom.ui.state.SessionItemFactory
import com.iscolt.serialcom.ui.state.openSerialSession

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
    val sessionItemFactory = remember(context) { SessionItemFactory(context.resources) }
    val lineEndingLf = stringResource(R.string.line_ending_lf)
    val lineEndingCrlf = stringResource(R.string.line_ending_crlf)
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
    var sheet by remember { mutableStateOf(SheetType.None) }
    var showTimestamp by rememberSaveable { mutableStateOf(appSettingsStore.loadShowTimestamp()) }
    var showFullTimestamp by rememberSaveable { mutableStateOf(appSettingsStore.loadShowFullTimestamp()) }
    var appLanguage by rememberSaveable { mutableStateOf(appSettingsStore.loadLanguage()) }
    var commonBaudRates by remember(context) {
        mutableStateOf(appSettingsStore.loadCommonBaudRates(defaultCommonBaudRates))
    }
    var sessions by remember(storedRecords, sessionItemFactory) {
        mutableStateOf(
            storedRecords.map { record ->
                SessionEntry(record.index, sessionItemFactory.create(record.kind, record.settings))
            }
        )
    }
    var sessionSettings by remember(storedRecords) {
        mutableStateOf(storedRecords.associate { it.index to it.settings })
    }

    val serialManager = remember { SerialSessionManager.shared }
    val runtimeStates by serialManager.states.collectAsState()
    val selectedEntry = sessions.firstOrNull { it.storageIndex == selectedSessionIndex } ?: sessions.firstOrNull()
    val activeSessionIndex = selectedEntry?.storageIndex ?: -1
    val selectedSession = selectedEntry?.item
    val selectedRuntime = runtimeStates[activeSessionIndex] ?: SerialRuntimeState()
    val selectedSettings = selectedSession?.let { session ->
        sessionSettings[activeSessionIndex] ?: SessionSerialSettings(
            devicePath = stringResource(
                if (session.kind == SessionKind.Forward) R.string.path_tty_gs0 else session.subtitleResId
            ),
            baudRate = stringResource(R.string.baud_rate_115200),
            dataBits = stringResource(R.string.data_bits_8),
            parity = stringResource(R.string.parity_none),
            stopBits = stringResource(R.string.stop_bits_1),
            flowControl = stringResource(R.string.flow_control_none),
            targetPath = if (session.kind == SessionKind.Forward) stringResource(R.string.path_tty_s1) else "",
            targetBaudRate = stringResource(R.string.baud_rate_115200),
            lineEnding = stringResource(R.string.line_ending_none)
        )
    }
    val pendingDeleteEntry = pendingDeleteIndex?.let { index -> sessions.firstOrNull { it.storageIndex == index } }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    fun dismissInput() {
        dismissFocusAndKeyboard(focusManager, keyboardController, view)
    }

    BackHandler(enabled = screen == AppScreen.Settings) {
        screen = AppScreen.Sessions
    }

    AppDrawerLayout(
        swipeEnabled = screen == AppScreen.Sessions,
        onDismissInput = ::dismissInput,
        drawerContent = { closeDrawer ->
            AppDrawerContent(
                appVersion = appVersion,
                sessions = sessions,
                runtimeStates = runtimeStates,
                activeSessionIndex = activeSessionIndex,
                screen = screen,
                settingsIcon = painterResource(R.drawable.ic_settings),
                settingsIconDescription = stringResource(R.string.settings_icon_description),
                appName = stringResource(R.string.app_name),
                description = stringResource(R.string.drawer_description),
                versionLabel = stringResource(R.string.app_version),
                settingsLabel = stringResource(R.string.nav_settings),
                onSessionSelected = {
                    selectedSessionIndex = it
                    screen = AppScreen.Sessions
                },
                onDeleteSession = { pendingDeleteIndex = it },
                onSettingsSelected = { screen = AppScreen.Settings },
                closeDrawer = closeDrawer
            )
        },
        content = { openDrawer ->
            if (screen == AppScreen.Settings) {
                SettingsPage(
                    onBack = { screen = AppScreen.Sessions },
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
                        SessionTopBar(
                            selectedSession = selectedSession,
                            selectedRuntime = selectedRuntime,
                            onOpenDrawer = { dismissInput(); openDrawer() },
                            onToggleSerial = {
                                dismissInput()
                                if (selectedSession != null && selectedSettings != null) {
                                    if (selectedRuntime.isRunning) {
                                        serialManager.close(activeSessionIndex)
                                    } else {
                                        openSerialSession(context, serialManager, activeSessionIndex, selectedSession.kind, selectedSettings)
                                    }
                                }
                            },
                            onEditSession = { dismissInput(); sheet = SheetType.SessionSettings },
                            onAddSession = { dismissInput(); sheet = SheetType.AddSession },
                            menuIcon = painterResource(R.drawable.ic_menu),
                            powerIcon = painterResource(R.drawable.ic_power),
                            editIcon = painterResource(R.drawable.ic_edit),
                            addIcon = painterResource(R.drawable.ic_add),
                            menuDescription = stringResource(R.string.menu_icon_description),
                            openDescription = stringResource(R.string.open_serial_icon_description),
                            closeDescription = stringResource(R.string.close_serial_icon_description),
                            editDescription = stringResource(R.string.edit_session_icon_description),
                            addDescription = stringResource(R.string.add_session_icon_description)
                        )
                    }
                ) { innerPadding ->
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize().padding(innerPadding).clearFocusAndHideKeyboardOnTap()
                    ) {
                        val expanded = maxWidth >= 600.dp
                        when {
                            selectedSession == null -> EmptySessionsScreen(onAddSession = { sheet = SheetType.AddSession })
                            selectedSettings != null -> TerminalScreen(
                                session = selectedSession,
                                sessionIndex = activeSessionIndex,
                                expanded = expanded,
                                showTimestamp = showTimestamp,
                                showFullTimestamp = showFullTimestamp,
                                runtime = selectedRuntime,
                                devicePaths = listOfNotNull(
                                    selectedSettings.devicePath,
                                    selectedSettings.targetPath.takeIf {
                                        selectedSession.kind == SessionKind.Forward && it.isNotBlank()
                                    }
                                ),
                                onSend = { text, sendMode, targetPath ->
                                    val lineEnding = when (selectedSettings.lineEnding) {
                                        lineEndingLf -> "\n"
                                        lineEndingCrlf -> "\r\n"
                                        else -> ""
                                    }
                                    serialManager.send(activeSessionIndex, text, sendMode, lineEnding, targetPath)
                                },
                                onClearLog = { serialManager.clearLog(activeSessionIndex) },
                                onRetry = {
                                    openSerialSession(context, serialManager, activeSessionIndex, selectedSession.kind, selectedSettings)
                                }
                            )
                        }
                    }
                }
            }
        }
    )

    SessionSheetHost(
        sheet = sheet,
        selectedSession = selectedSession,
        selectedSettings = selectedSettings,
        pendingDeleteEntry = pendingDeleteEntry,
        commonBaudRates = commonBaudRates,
        onRememberBaudRate = { rate ->
            commonBaudRates = appSettingsStore.saveCommonBaudRates(commonBaudRates + rate)
        },
        onDismissSheet = { sheet = SheetType.None },
        onCreateSession = { draft ->
            val nextIndex = (sessions.maxOfOrNull { it.storageIndex } ?: -1) + 1
            val settings = draft.toSerialSettings()
            sessions = sessions + SessionEntry(nextIndex, sessionItemFactory.create(draft.kind, settings))
            sessionSettings = sessionSettings + (nextIndex to settings)
            settingsStore.saveSession(nextIndex, draft.kind, settings)
            selectedSessionIndex = nextIndex
            if (draft.openAfterCreate) {
                openSerialSession(context, serialManager, nextIndex, draft.kind, settings)
            }
        },
        onSaveSession = { settings ->
            if (selectedSession != null && activeSessionIndex >= 0) {
                sessionSettings = sessionSettings + (activeSessionIndex to settings)
                sessions = sessions.map { entry ->
                    if (entry.storageIndex == activeSessionIndex) {
                        entry.copy(item = sessionItemFactory.create(selectedSession.kind, settings))
                    } else entry
                }
                settingsStore.saveSession(activeSessionIndex, selectedSession.kind, settings)
                sheet = SheetType.None
            }
        },
        onDismissDelete = { pendingDeleteIndex = null },
        onConfirmDelete = { deleteIndex ->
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
            if (selectedSessionIndex == -1) screen = AppScreen.Sessions
            pendingDeleteIndex = null
        }
    )
}
