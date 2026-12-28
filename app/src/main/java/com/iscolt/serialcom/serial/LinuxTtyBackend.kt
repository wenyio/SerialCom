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
        val input = FileInputStream(config.devicePath)
        try {
            val output = FileOutputStream(config.devicePath)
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
        val command = mutableListOf(
            "/system/bin/stty",
            "-F",
            config.devicePath,
            config.baudRate.toString(),
            "cs${config.dataBits}"
        )
        command += if (config.stopBits == 2) "cstopb" else "-cstopb"
        when (config.parity) {
            SerialParity.NONE -> command += "-parenb"
            SerialParity.EVEN -> command += listOf("parenb", "-parodd")
            SerialParity.ODD -> command += listOf("parenb", "parodd")
        }
        when (config.flowControl) {
            SerialFlowControl.NONE -> command += listOf("-crtscts", "-ixon", "-ixoff")
            SerialFlowControl.HARDWARE -> command += listOf("crtscts", "-ixon", "-ixoff")
            SerialFlowControl.SOFTWARE -> command += listOf("-crtscts", "ixon", "ixoff")
        }
        command += listOf("-icanon", "-echo", "min", "0", "time", "1")
        val process = try {
            ProcessBuilder(command).redirectErrorStream(true).start()
        } catch (error: IOException) {
            throw IOException("stty is unavailable; cannot configure ${config.devicePath}", error)
        }
        if (!process.waitFor(2, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            throw IOException("Timed out while configuring ${config.devicePath}")
        }
        if (process.exitValue() != 0) {
            val output = process.inputStream.bufferedReader().use { it.readText().trim() }
            throw IOException(output.ifEmpty { "Unable to configure ${config.devicePath}" })
        }
    }
}
