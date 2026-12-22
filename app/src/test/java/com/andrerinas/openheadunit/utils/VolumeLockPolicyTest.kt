package com.andrerinas.openheadunit.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The volume lock: levels go back where they were, and volume keys do nothing. */
class VolumeLockPolicyTest {

    @Test
    fun `a moved level goes back`() {
        assertEquals(9, VolumeLockPolicy.restoreTo(held = 9, current = 12))
        assertEquals(9, VolumeLockPolicy.restoreTo(held = 9, current = 0))
    }

    @Test
    fun `an unmoved or unheld level is left alone`() {
        assertNull(VolumeLockPolicy.restoreTo(held = 9, current = 9))
        assertNull(VolumeLockPolicy.restoreTo(held = null, current = 4))
    }

    @Test
    fun `only volume keys are dropped, and only while locked`() {
        assertTrue(VolumeLockPolicy.dropsKey(locked = true, isVolumeKey = true))
        assertFalse(VolumeLockPolicy.dropsKey(locked = true, isVolumeKey = false))
        assertFalse(VolumeLockPolicy.dropsKey(locked = false, isVolumeKey = true))
    }
}
