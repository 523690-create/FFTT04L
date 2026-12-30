package com.example.FFTT04M

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The USB ack unlocks deleting recordings, so anything doubtful must not read as "all received". */
class UsbAckTest {
    @get:Rule val tmp = TemporaryFolder()

    private val ack = "{\"type\":\"fftt_usb_ack\",\"status\":\"received\",\"received_count\":90," +
        "\"received_ms\":1781000000000,\"by\":\"FFTT04D desktop\"}"

    private fun count(text: String) =
        GalleryTransfer.ackedCount(File(tmp.root, "ack.json").apply { writeText(text) })

    @Test fun readsTheDesktopsCount() = assertEquals(90, count(ack))
    @Test fun missingFileIsNoAck() = assertNull(GalleryTransfer.ackedCount(File(tmp.root, "none.json")))
    @Test fun halfPushedFileIsNoAckYet() {
        for (n in 0 until ack.length) assertNull("cut at $n", count(ack.take(n)))
    }
    @Test fun ackWithoutCountConfirmsNothing() = assertEquals(0, count("{\"status\":\"received\"}"))
}
