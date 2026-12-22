package com.andrerinas.openheadunit.connection.wifi.modes.nativeaa

import com.andrerinas.openheadunit.connection.wifi.modes.nativeaa.NativeDriverSelectionPolicy.Mode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A session the app ended itself comes back to the same phone without asking. */
class PlannedRestartPickPolicyTest {

    private val phone = "AA:BB:CC:DD:FC:BB"

    @Test
    fun `ask every time still asks on a fresh connection`() {
        assertNull(PlannedRestartPickPolicy.autoPick(Mode.ALWAYS, null, settingsRestartActive = false, lastPhones = listOf(phone)))
    }

    @Test
    fun `a settings restart wakes the phone it just had`() {
        assertEquals(phone, PlannedRestartPickPolicy.autoPick(Mode.ALWAYS, null, settingsRestartActive = true, lastPhones = listOf(phone)))
    }

    @Test
    fun `a pick already made, another mode, or no known phone changes nothing`() {
        assertNull(PlannedRestartPickPolicy.autoPick(Mode.ALWAYS, "11:22:33:44:55:66", true, listOf(phone)))
        Mode.values().filter { it != Mode.ALWAYS }.forEach {
            assertNull(PlannedRestartPickPolicy.autoPick(it, null, true, listOf(phone)))
        }
        assertNull(PlannedRestartPickPolicy.autoPick(Mode.ALWAYS, null, true, emptyList()))
    }
}
