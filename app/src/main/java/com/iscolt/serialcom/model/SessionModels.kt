package com.iscolt.serialcom.model

import androidx.annotation.StringRes
import com.iscolt.serialcom.R

enum class AppScreen { Sessions, Settings }
enum class SheetType { None, AddSession, SessionSettings }
enum class SessionKind { Serial, Forward }

data class SessionItem(
    @StringRes val nameResId: Int,
    @StringRes val subtitleResId: Int,
    @StringRes val configResId: Int,
    @StringRes val statusResId: Int,
    @StringRes val rxResId: Int,
    @StringRes val txResId: Int,
    val connected: Boolean,
    val kind: SessionKind,
    @StringRes val targetNameResId: Int? = null,
    val displaySubtitle: String? = null,
    val displayConfig: String? = null
)

val previewSessions = listOf(
    SessionItem(
        nameResId = R.string.session_virtual_serial_name,
        subtitleResId = R.string.path_tty_gs0,
        configResId = R.string.config_115200_8n1,
        statusResId = R.string.status_not_open,
        rxResId = R.string.sample_rx_124_mb,
        txResId = R.string.sample_rx_864_kb,
        connected = false,
        kind = SessionKind.Serial
    ),
    SessionItem(
        nameResId = R.string.session_mcu_uart1_name,
        subtitleResId = R.string.path_tty_s1,
        configResId = R.string.config_115200_8n1,
        statusResId = R.string.status_not_open,
        rxResId = R.string.sample_rx_864_kb,
        txResId = R.string.sample_rx_124_mb,
        connected = false,
        kind = SessionKind.Serial
    ),
    SessionItem(
        nameResId = R.string.session_computer_mcu_name,
        subtitleResId = R.string.path_tty_gs0_to_tty_s1,
        configResId = R.string.config_bidirectional_forward,
        statusResId = R.string.status_not_open,
        rxResId = R.string.sample_rx_124_mb,
        txResId = R.string.sample_rx_864_kb,
        connected = false,
        kind = SessionKind.Forward,
        targetNameResId = R.string.session_mcu_name
    ),
    SessionItem(
        nameResId = R.string.session_debug_serial_name,
        subtitleResId = R.string.path_tty_s2,
        configResId = R.string.config_921600_8n1,
        statusResId = R.string.status_not_open,
        rxResId = R.string.sample_zero_bytes,
        txResId = R.string.sample_zero_bytes,
        connected = false,
        kind = SessionKind.Serial
    )
)
