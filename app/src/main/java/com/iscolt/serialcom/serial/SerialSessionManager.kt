package com.iscolt.serialcom.serial

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext
import java.io.InterruptedIOException
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

class SerialSessionManager(
    private val backend: LinuxTtyBackend = LinuxTtyBackend()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handles = ConcurrentHashMap<Int, List<LinuxTtyBackend.Handle>>()
    private val jobs = ConcurrentHashMap<Int, Job>()
    private val operationLocks = ConcurrentHashMap<Int, Any>()
    private val closingIndices = ConcurrentHashMap.newKeySet<Int>()
    private val pathOwners = ConcurrentHashMap<String, Int>()
    private val _states = MutableStateFlow<Map<Int, SerialRuntimeState>>(emptyMap())
    val states: StateFlow<Map<Int, SerialRuntimeState>> = _states.asStateFlow()

    fun open(
        index: Int,
        primary: SerialConfig,
        secondary: SerialConfig? = null,
        direction: ForwardDirection = ForwardDirection.BIDIRECTIONAL
    ) {
        val lock = operationLocks.computeIfAbsent(index) { Any() }
        synchronized(lock) {
            if (jobs[index]?.isActive == true || _states.value[index]?.state == SerialSessionState.OPENING) {
                Log.d(TAG, "open index=$index ignored=already_running_or_opening")
                return
            }
            update(index) {
                it.copy(
                    state = SerialSessionState.OPENING,
                    lastError = null,
                    lastErrorKind = SerialErrorKind.UNKNOWN
                )
            }
        }
        Log.i(TAG, "open index=$index primary=${primary.devicePath} secondary=${secondary?.devicePath ?: "-"} direction=$direction")
        scope.launch {
            synchronized(lock) {
                try {
                    val paths = listOfNotNull(primary.devicePath, secondary?.devicePath)
                    val conflict = paths.firstOrNull { owner ->
                        pathOwners[owner]?.let { it != index } == true
                    }
                    require(conflict == null) { "Serial port is already in use: $conflict" }
                    require(paths.distinct().size == paths.size) { "Forwarding endpoints must be different" }

                    val opened = mutableListOf<LinuxTtyBackend.Handle>()
                    try {
                        opened += backend.open(primary)
                        secondary?.let { opened += backend.open(it) }
                    } catch (throwable: Throwable) {
                        opened.forEach { handle -> runCatching { backend.close(handle) } }
                        throw throwable
                    }
                    handles[index] = opened
                    paths.forEach { pathOwners[it] = index }
                    update(index) {
                        it.copy(
                            state = SerialSessionState.RUNNING,
                            lastError = null,
                            lastErrorKind = SerialErrorKind.UNKNOWN
                        )
                    }
                    Log.i(TAG, "open index=$index result=success endpoints=${paths.joinToString(",")}")
                    jobs[index] = launchReadLoop(index, primary, secondary, direction)
                } catch (throwable: Throwable) {
                    Log.e(TAG, "open index=$index result=failure message=${throwable.message}", throwable)
                    update(index) {
                        it.copy(
                            state = SerialSessionState.ERROR,
                            lastError = throwable.message ?: throwable.javaClass.simpleName,
                            lastErrorKind = errorKind(throwable)
                        )
                    }
                }
            }
        }
    }

    fun close(index: Int) {
        Log.i(TAG, "close index=$index")
        val lock = operationLocks.computeIfAbsent(index) { Any() }
        closingIndices.add(index)
        scope.launch {
            synchronized(lock) {
                try {
                    jobs.remove(index)?.cancel()
                    releaseResources(index)
                    update(index) { it.copy(state = SerialSessionState.STOPPED) }
                    Log.i(TAG, "close index=$index result=success")
                } finally {
                    closingIndices.remove(index)
                }
            }
        }
    }

    fun sendText(index: Int, text: String, lineEnding: String = "") {
        send(index, text, SerialSendMode.TEXT, lineEnding)
    }

    fun send(
        index: Int,
        input: String,
        mode: SerialSendMode = SerialSendMode.TEXT,
        lineEnding: String = "",
        targetPath: String? = null
    ) {
        if (input.isEmpty()) return
        val data = try {
            encodeSendPayload(input, mode, lineEnding)
        } catch (_: IllegalArgumentException) {
            Log.e(TAG, "send index=$index result=failure message=invalid_payload")
            return
        }
        logPayload("send index=$index mode=$mode", data)
        scope.launch {
            val handle = handles[index]
                ?.firstOrNull { targetPath == null || it.path == targetPath }
            if (handle == null) {
                Log.e(TAG, "send index=$index result=failure message=serial_not_open")
                update(index) { it.copy(state = SerialSessionState.ERROR, lastError = "Serial port is not open") }
                return@launch
            }
            try {
                val written = backend.write(handle, data)
                if (written != data.size) {
                    error("Only $written of ${data.size} bytes were sent")
                }
                update(index) {
                    it.copy(
                        txBytes = it.txBytes + written,
                        messages = appendMessage(
                            it.messages,
                            data.copyOf(written),
                            isTx = true,
                            targetPath = handle.path
                        )
                    )
                }
                Log.d(TAG, "send index=$index result=success bytes=$written")
            } catch (throwable: Throwable) {
                Log.e(TAG, "send index=$index result=failure message=${throwable.message}", throwable)
                update(index) {
                    it.copy(
                        state = SerialSessionState.ERROR,
                        lastError = throwable.message,
                        lastErrorKind = errorKind(throwable)
                    )
                }
            }
        }
    }

    fun clearLog(index: Int) {
        update(index) { it.copy(messages = emptyList()) }
    }

    fun reportError(index: Int, error: Throwable) {
        update(index) {
            it.copy(
                state = SerialSessionState.ERROR,
                lastError = error.message ?: error.javaClass.simpleName,
                lastErrorKind = errorKind(error)
            )
        }
    }

    fun state(index: Int): SerialRuntimeState = states.value[index] ?: SerialRuntimeState()

    fun remove(index: Int) {
        val lock = operationLocks.computeIfAbsent(index) { Any() }
        closingIndices.add(index)
        scope.launch {
            synchronized(lock) {
                try {
                    jobs.remove(index)?.cancel()
                    releaseResources(index)
                    _states.value = _states.value - index
                } finally {
                    closingIndices.remove(index)
                }
            }
        }
    }

    fun closeAll() {
        states.value.keys.forEach(::close)
    }

    private fun launchReadLoop(
        index: Int,
        primary: SerialConfig,
        secondary: SerialConfig?,
        direction: ForwardDirection
    ): Job {
        return scope.launch {
            try {
                val sessionHandles = handles[index] ?: return@launch
                val buffer = ByteArray(4096)
                if (secondary == null) {
                    while (isActive && jobs[index] != null) {
                        val count = backend.read(sessionHandles[0], buffer)
                        if (count > 0) {
                            val data = buffer.copyOf(count)
                            logPayload("receive index=$index path=${sessionHandles[0].path}", data)
                            update(index) {
                                it.copy(
                                    rxBytes = it.rxBytes + count,
                                    messages = appendMessage(
                                        it.messages,
                                        data,
                                        isTx = false,
                                        sourcePath = sessionHandles[0].path
                                    )
                                )
                            }
                        } else {
                            delay(20)
                        }
                    }
                } else {
                    val forwardJobs = when (direction) {
                        ForwardDirection.BIDIRECTIONAL -> listOf(
                            launch { forwardLoop(index, sessionHandles[0], sessionHandles[1], buffer) },
                            launch { forwardLoop(index, sessionHandles[1], sessionHandles[0], ByteArray(4096)) }
                        )
                        ForwardDirection.PRIMARY_TO_SECONDARY -> listOf(
                            launch { forwardLoop(index, sessionHandles[0], sessionHandles[1], buffer) }
                        )
                        ForwardDirection.SECONDARY_TO_PRIMARY -> listOf(
                            launch { forwardLoop(index, sessionHandles[1], sessionHandles[0], buffer) }
                        )
                    }
                    forwardJobs.forEach { it.join() }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Throwable) {
                val currentJob = currentCoroutineContext()[Job]
                if (!currentCoroutineContext().isActive || closingIndices.contains(index) || jobs[index] !== currentJob) {
                    Log.d(TAG, "receive index=$index ignored=closed message=${error.message}")
                    return@launch
                }
                Log.e(TAG, "receive index=$index result=disconnected message=${error.message}", error)
                releaseResources(index)
                update(index) {
                    it.copy(
                        state = SerialSessionState.DISCONNECTED,
                        lastError = error.message ?: error.javaClass.simpleName,
                        lastErrorKind = errorKind(error)
                    )
                }
            }
        }
    }

    private suspend fun forwardLoop(
        index: Int,
        source: LinuxTtyBackend.Handle,
        target: LinuxTtyBackend.Handle,
        buffer: ByteArray
    ) {
        try {
            while (currentCoroutineContext().isActive && jobs[index] != null) {
                val count = backend.read(source, buffer)
                if (count > 0) {
                    val data = buffer.copyOf(count)
                    val written = backend.write(target, data)
                    logPayload("receive index=$index path=${source.path} forward=true", data)
                    logPayload("send index=$index path=${target.path} forward=true", data)
                    update(index) {
                        it.copy(
                            rxBytes = it.rxBytes + count,
                            txBytes = it.txBytes + written,
                            messages = appendMessage(
                                it.messages,
                                data,
                                isTx = false,
                                sourcePath = source.path,
                                targetPath = target.path
                            )
                        )
                    }
                } else {
                    delay(20)
                }
            }
        } catch (error: InterruptedIOException) {
            if (!currentCoroutineContext().isActive || jobs[index] == null) {
                return
            }
            throw error
        }
    }

    private fun releaseResources(index: Int) {
        handles.remove(index)?.forEach { handle -> runCatching { backend.close(handle) } }
        pathOwners.entries.removeIf { it.value == index }
        jobs.remove(index)
    }

    private fun update(index: Int, transform: (SerialRuntimeState) -> SerialRuntimeState) {
        val current = _states.value[index] ?: SerialRuntimeState()
        _states.value = _states.value + (index to transform(current))
    }

    private fun errorKind(error: Throwable): SerialErrorKind {
        return (error as? SerialBackendException)?.kind ?: SerialErrorKind.UNKNOWN
    }

    private fun appendMessage(
        messages: List<TerminalMessage>,
        data: ByteArray,
        isTx: Boolean,
        sourcePath: String? = null,
        targetPath: String? = null
    ): List<TerminalMessage> {
        val next = messages + TerminalMessage(
            data = data,
            timestampMillis = System.currentTimeMillis(),
            isTx = isTx,
            sourcePath = sourcePath,
            targetPath = targetPath
        )
        return if (next.size > 500) next.takeLast(500) else next
    }

    private fun logPayload(prefix: String, data: ByteArray) {
        val hex = data.joinToString(" ") { byte -> "%02X".format(byte.toInt() and 0xFF) }
        val parts = hex.chunked(PAYLOAD_LOG_CHUNK_LENGTH).ifEmpty { listOf("") }
        parts.forEachIndexed { index, part ->
            Log.d(TAG, "$prefix bytes=${data.size} payloadPart=${index + 1}/${parts.size} hex=$part")
        }
    }

    companion object {
        private const val TAG = "SerialCom.Serial"
        private const val PAYLOAD_LOG_CHUNK_LENGTH = 768
        val shared: SerialSessionManager by lazy(::SerialSessionManager)
    }
}
