package com.iscolt.serialcom

import com.iscolt.serialcom.serial.SerialSendMode
import com.iscolt.serialcom.serial.encodeSendPayload
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class SerialPayloadTest {
    @Test
    fun hexInputIsDecodedAndLineEndingIsAppended() {
        assertArrayEquals(
            byteArrayOf(0x32, 0x34, 0x0D, 0x0A),
            encodeSendPayload("32 34", SerialSendMode.HEX, "\r\n")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun oddHexInputIsRejected() {
        encodeSendPayload("3", SerialSendMode.HEX)
    }
}
