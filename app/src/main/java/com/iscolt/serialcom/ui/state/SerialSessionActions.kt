package com.iscolt.serialcom.ui.state

import android.content.Context
import com.iscolt.serialcom.model.SessionKind
import com.iscolt.serialcom.serial.SerialSessionManager
import com.iscolt.serialcom.service.SerialService
import com.iscolt.serialcom.ui.sheets.SessionSerialSettings
import com.iscolt.serialcom.ui.sheets.toPrimaryConfig
import com.iscolt.serialcom.ui.sheets.toSecondaryConfig

fun openSerialSession(
    context: Context,
    serialManager: SerialSessionManager,
    index: Int,
    kind: SessionKind,
    settings: SessionSerialSettings
) {
    runCatching {
        SerialService.start(context)
        serialManager.open(
            index,
            settings.toPrimaryConfig(context.resources),
            if (kind == SessionKind.Forward) settings.toSecondaryConfig(context.resources) else null,
            settings.forwardDirection
        )
    }.onFailure { error ->
        serialManager.reportError(index, error)
    }
}
