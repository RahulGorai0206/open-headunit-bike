package com.andrerinas.openheadunit.aap

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The projection pill's lock: while on, only its own button takes a touch. */
class HudLockPolicyTest {

    @Test
    fun `unlocked, every touch goes where it always went`() {
        assertEquals(HudLockPolicy.Owner.NORMAL, HudLockPolicy.owner(locked = false, downOnLockButton = false))
        assertEquals(HudLockPolicy.Owner.NORMAL, HudLockPolicy.owner(locked = false, downOnLockButton = true))
    }

    @Test
    fun `locked, a touch anywhere else is dropped`() {
        assertEquals(HudLockPolicy.Owner.BLOCKED, HudLockPolicy.owner(locked = true, downOnLockButton = false))
    }

    @Test
    fun `locked, the lock button still unlocks`() {
        assertEquals(HudLockPolicy.Owner.LOCK_BUTTON, HudLockPolicy.owner(locked = true, downOnLockButton = true))
    }

    @Test
    fun `a second finger during the unlock tap goes nowhere`() {
        assertTrue(HudLockPolicy.passToLockButton(1))
        assertFalse(HudLockPolicy.passToLockButton(2))
    }
}
