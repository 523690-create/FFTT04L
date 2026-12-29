package com.example.FFTT04M

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.random.Random

/** A transfer cut off mid-file must not leave a half-written file behind. */
class GalleryTransferWriteTest {
    @get:Rule val tmp = TemporaryFolder()
    private val audio = Random(1).nextBytes(200_000)   // incompressible, so half the zip = about half the clip

    private fun bundle(): ByteArray = ByteArrayOutputStream().also { o ->
        ZipOutputStream(o).use { it.putNextEntry(ZipEntry("a.wav")); it.write(audio); it.closeEntry() }
    }.toByteArray()

    private fun receive(bytes: ByteArray, target: File) = ZipInputStream(ByteArrayInputStream(bytes)).use {
        it.nextEntry
        GalleryTransfer.writeAtomically(target, it)
    }

    @Test fun droppedLinkLeavesNothing_andRetrySucceeds() {
        val target = File(tmp.root, "a.wav")
        val full = bundle()
        try { receive(full.copyOf(full.size / 2), target); fail("expected an IOException") } catch (_: IOException) { }
        assertEquals(emptyList<String>(), tmp.root.list()!!.toList())
        receive(full, target)
        assertArrayEquals(audio, target.readBytes())
        assertEquals(listOf("a.wav"), tmp.root.list()!!.toList())
    }

    @Test fun droppedLinkKeepsExistingFile_completeOneReplacesIt() {
        val target = File(tmp.root, "a.txt").apply { writeText("my label") }
        val full = bundle()
        try { receive(full.copyOf(full.size / 2), target); fail("expected an IOException") } catch (_: IOException) { }
        assertEquals("my label", target.readText())
        receive(full, target)
        assertArrayEquals(audio, target.readBytes())
    }

    @Test fun namesWithPathsAreRefused() {
        assertTrue(GalleryTransfer.isPlainFileName("cough_20260708_124514_945.wav"))
        assertFalse(GalleryTransfer.isPlainFileName("../evil.wav"))
        assertFalse(GalleryTransfer.isPlainFileName("sub\\evil.wav"))
    }
}
