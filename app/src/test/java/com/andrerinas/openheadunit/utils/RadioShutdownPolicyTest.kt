package com.andrerinas.openheadunit.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The home's Disconnect all: what the user is told after the radios were asked to switch off. */
class RadioShutdownPolicyTest {

    @Test
    fun `without root or local ADB the user switches them`() {
        assertEquals(RadioShutdownPolicy.Outcome.NoRoute,
            RadioShutdownPolicy.outcome(routeAvailable = false, wifiOn = false, bluetoothOn = false))
    }

    @Test
    fun `both off is done`() {
        assertEquals(RadioShutdownPolicy.Outcome.AllOff,
            RadioShutdownPolicy.outcome(routeAvailable = true, wifiOn = false, bluetoothOn = false))
    }

    @Test
    fun `a radio still on is named`() {
        assertEquals(
            RadioShutdownPolicy.Outcome.StillOn(listOf(RadioShutdownPolicy.Radio.BLUETOOTH)),
            RadioShutdownPolicy.outcome(routeAvailable = true, wifiOn = false, bluetoothOn = true)
        )
    }

    @Test
    fun `the command switches both radios with the shell's own switch`() {
        assertTrue(RadioShutdownPolicy.COMMAND.contains("svc wifi disable"))
        assertTrue(RadioShutdownPolicy.COMMAND.contains("svc bluetooth disable"))
    }
}
