package com.pocketmedia.app

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class SecurityAndZipUnitTest {

    @Test
    fun testZipSlipProtectionValidation() {
        val baseDir = File("/tmp/hosted_websites/site1")
        val safeFile = File(baseDir, "index.html")
        val maliciousFile = File(baseDir, "../../../etc/passwd")

        assertTrue("Safe file must be within canonical path", safeFile.canonicalPath.startsWith(baseDir.canonicalPath))
        assertFalse("Malicious path traversal must be rejected", maliciousFile.canonicalPath.startsWith(baseDir.canonicalPath))
    }

    @Test
    fun testRangeHeaderParsing() {
        val rangeHeader = "bytes=100-499"
        assertTrue(rangeHeader.startsWith("bytes="))
        val ranges = rangeHeader.substring(6).split("-")
        assertEquals(100L, ranges[0].toLong())
        assertEquals(499L, ranges[1].toLong())
    }
}
