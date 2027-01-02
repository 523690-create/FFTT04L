package com.example.FFTT04M

import com.example.FFTT04M.cough.CoughWav
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.io.FilterOutputStream
import java.io.IOException

/** A clip that can't be written in full must raise an error and leave no cut-off .wav in the gallery. */
class CoughWavTest {
    @get:Rule val tmp = TemporaryFolder()

    /** Lets the header through, then fails like a full disk. */
    private class FullDisk(f: File) : FilterOutputStream(FileOutputStream(f)) {
        override fun write(b: ByteArray) {
            if (b.size > 44) { out.write(b, 0, 10); throw IOException("ENOSPC") }
            out.write(b)
        }
    }

    @Test fun writesTheWholeClip() {
        val f = File(tmp.root, "a.wav")
        CoughWav.write(f, FloatArray(1000), 44100)
        assertEquals(2044L, f.length())
    }

    @Test fun fullDiskThrowsAndLeavesNothing() {
        val f = File(tmp.root, "a.wav")
        assertThrows(IOException::class.java) { CoughWav.writeWith(f, FloatArray(1000), 44100) { FullDisk(it) } }
        assertEquals(0, tmp.root.list()!!.size)
    }
}
