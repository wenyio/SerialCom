package com.iscolt.serialcom.serial

import java.io.File

object SerialDeviceDiscovery {
    private val serialDeviceName = Regex(
        "tty(?:S|GS|USB|ACM|AMA|HS|HSL|MSM|MT|THS|O|XRUSB|AP|LP|FIQ)\\d+"
    )

    fun discover(devDirectory: File = File("/dev")): List<String> {
        return runCatching {
            devDirectory.listFiles { _, name -> serialDeviceName.matches(name) }
                .orEmpty()
                .filter(File::exists)
                .map(File::getAbsolutePath)
                .sorted()
        }.getOrDefault(emptyList())
    }
}
