package com.bascevir.app

import com.bascevir.app.core.update.SemVerComparator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SemVerComparatorTest {

    @Test
    fun detectsNewerMajorMinorAndPatchVersions() {
        assertTrue(SemVerComparator.isNewerVersion("v0.3.0", "0.2.0"))
        assertTrue(SemVerComparator.isNewerVersion("0.2.1", "0.2.0"))
        assertTrue(SemVerComparator.isNewerVersion("1.0.0", "0.9.9"))
        assertTrue(SemVerComparator.isNewerVersion("v0.2.0", "0.2.0-dev.5"))
    }

    @Test
    fun returnsFalseForEqualOrOlderVersions() {
        assertFalse(SemVerComparator.isNewerVersion("v0.3.0", "0.3.0"))
        assertFalse(SemVerComparator.isNewerVersion("0.2.0", "0.3.0"))
        assertFalse(SemVerComparator.isNewerVersion("0.1.9", "0.2.0"))
        assertFalse(SemVerComparator.isNewerVersion("", "0.2.0"))
    }
}
