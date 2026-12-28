package com.iscolt.serialcom.serial

import java.util.UUID

enum class SerialSessionState {
    STOPPED,
    OPENING,
    RUNNING,
    ERROR,
    DISCONNECTED
}

enum class SerialErrorKind {
    UNKNOWN,
    ACCESS,
    CONFIGURATION
}

class SerialBackendException(
    val kind: SerialErrorKind,
    message: String,
    cause: Throwable? = null
) : java.io.IOException(message, cause)

enum class SerialDisplayMode {
    TEXT,
    HEX
}

enum class SerialSendMode {
    TEXT,
    HEX
}

enum class ForwardDirection {
    BIDIRECTIONAL,
    PRIMARY_TO_SECONDARY,
    SECONDARY_TO_PRIMARY
}

data class SerialConfig(
    val devicePath: String,
    val baudRate: Int,
    val dataBits: Int = 8,
    val parity: SerialParity = SerialParity.NONE,
    val stopBits: Int = 1,
    val flowControl: SerialFlowControl = SerialFlowControl.NONE
)

enum class SerialParity {
    NONE,
    EVEN,
    ODD
}

enum class SerialFlowControl {
    NONE,
    HARDWARE,
    SOFTWARE
}

data class TerminalMessage(
    val data: ByteArray,
    val timestampMillis: Long,
    val isTx: Boolean,
    val sourcePath: String? = null,
    val targetPath: String? = null
)

data class SerialRuntimeState(
    val state: SerialSessionState = SerialSessionState.STOPPED,
    val rxBytes: Long = 0,
    val txBytes: Long = 0,
    val messages: List<TerminalMessage> = emptyList(),
    val lastError: String? = null,
    val lastErrorKind: SerialErrorKind = SerialErrorKind.UNKNOWN
) {
    val isRunning: Boolean
        get() = state == SerialSessionState.RUNNING
}

data class BridgeRuntime(
    val sourcePath: String,
    val targetPath: String,
    val sourceToTargetBytes: Long = 0,
    val targetToSourceBytes: Long = 0
)

data class SerialSessionHandle(
    val id: String = UUID.randomUUID().toString(),
    val primaryPath: String,
    val secondaryPath: String? = null
)
