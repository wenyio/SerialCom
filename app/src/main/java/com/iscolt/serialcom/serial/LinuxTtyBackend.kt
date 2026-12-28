package com.iscolt.serialcom.serial

import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

class LinuxTtyBackend {
    class Handle(
        val input: FileInputStream,
        val output: FileOutputStream,
        val path: String
    )

    fun open(config: SerialConfig): Handle {
        val input = try {
            FileInputStream(config.devicePath)
        } catch (error: Throwable) {
            throw SerialBackendException(
                SerialErrorKind.ACCESS,
                "Unable to open ${config.devicePath}: ${error.message ?: error.javaClass.simpleName}",
                error
            )
        }
        try {
            val output = try {
                FileOutputStream(config.devicePath)
            } catch (error: Throwable) {
                throw SerialBackendException(
                    SerialErrorKind.ACCESS,
                    "Unable to open ${config.devicePath}: ${error.message ?: error.javaClass.simpleName}",
                    error
                )
            }
            val handle = Handle(input, output, config.devicePath)
            try {
                configure(config)
                return handle
            } catch (throwable: Throwable) {
                close(handle)
                throw throwable
            }
        } catch (throwable: Throwable) {
            runCatching { input.close() }
            throw throwable
        }
    }

    fun read(handle: Handle, buffer: ByteArray): Int = handle.input.read(buffer)

    fun write(handle: Handle, data: ByteArray): Int {
        handle.output.write(data)
        handle.output.flush()
        return data.size
    }

    fun close(handle: Handle) {
        runCatching { handle.input.close() }
        runCatching { handle.output.close() }
    }

    private fun configure(config: SerialConfig) {
        val options = mutableListOf(
            "-F",
            config.devicePath,
            config.baudRate.toString(),
            "cs${config.dataBits}"
        )
        options += if (config.stopBits == 2) "cstopb" else "-cstopb"
        when (config.parity) {
            SerialParity.NONE -> options += "-parenb"
            SerialParity.EVEN -> options += listOf("parenb", "-parodd")
            SerialParity.ODD -> options += listOf("parenb", "parodd")
        }
        when (config.flowControl) {
            SerialFlowControl.NONE -> options += listOf("-crtscts", "-ixon", "-ixoff")
            SerialFlowControl.HARDWARE -> options += listOf("crtscts", "-ixon", "-ixoff")
            SerialFlowControl.SOFTWARE -> options += listOf("-crtscts", "ixon", "ixoff")
        }
        options += listOf("-icanon", "-echo", "min", "0", "time", "1")

        var lastError: Throwable? = null
        for (command in listOf(listOf("/system/bin/stty") + options, listOf("/system/bin/toybox", "stty") + options)) {
            try {
                val process = ProcessBuilder(command).redirectErrorStream(true).start()
                if (!process.waitFor(2, TimeUnit.SECONDS)) {
                    process.destroyForcibly()
                    throw IOException("Timed out while configuring ${config.devicePath}")
                }
                if (process.exitValue() == 0) {
                    return
                }
                val output = process.inputStream.bufferedReader().use { it.readText().trim() }
                lastError = IOException(output.ifEmpty { "Unable to configure ${config.devicePath}" })
            } catch (error: Throwable) {
                lastError = error
            }
        }
        throw SerialBackendException(
            SerialErrorKind.CONFIGURATION,
            "Unable to configure ${config.devicePath}: ${lastError?.message ?: "unsupported serial parameters"}",
            lastError
        )
    }
}
