package com.iscolt.serialcom.serial

import java.io.File

object SerialDeviceDiscovery {
    private val serialDevicePrefixes = listOf(
        "ttyS",
        "ttyGS",
        "ttyUSB",
        "ttyACM",
        "ttyAMA",
        "ttyHS",
        "ttyHSL",
        "ttyMSM",
        "ttyMT",
        "ttyTHS",
        "ttyO",
        "ttyXRUSB",
        "ttyAP",
        "ttyLP",
        "ttyFIQ"
    )

    fun discover(devDirectory: File = File("/dev"), maxIndex: Int = 63): List<String> {
        return runCatching {
            serialDevicePrefixes
                .asSequence()
                .flatMap { prefix ->
                    (0..maxIndex).asSequence().map { index -> File(devDirectory, "$prefix$index") }
                }
                .filter(File::exists)
                .map(File::getAbsolutePath)
                .sorted()
                .toList()
        }.getOrDefault(emptyList())
    }
}
