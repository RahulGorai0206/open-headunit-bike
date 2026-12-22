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

    @Test
    fun `switching on is done when both read on`() {
        assertEquals(RadioShutdownPolicy.Outcome.AllOff,
            RadioShutdownPolicy.onOutcome(routeAvailable = true, wifiOn = true, bluetoothOn = true))
    }

    @Test
    fun `switching on names a radio still off`() {
        assertEquals(
            RadioShutdownPolicy.Outcome.StillOn(listOf(RadioShutdownPolicy.Radio.WIFI)),
            RadioShutdownPolicy.onOutcome(routeAvailable = true, wifiOn = false, bluetoothOn = true)
        )
        assertEquals(RadioShutdownPolicy.Outcome.NoRoute,
            RadioShutdownPolicy.onOutcome(routeAvailable = false, wifiOn = true, bluetoothOn = true))
    }

    @Test
    fun `the on command switches both radios on`() {
        assertTrue(RadioShutdownPolicy.ON_COMMAND.contains("svc wifi enable"))
        assertTrue(RadioShutdownPolicy.ON_COMMAND.contains("svc bluetooth enable"))
    }
}
