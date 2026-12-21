package com.andrerinas.openheadunit.aap

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The battery badge on the projection screen. */
class BatteryBadgePolicyTest {

    @Test
    fun `level over scale is a percentage`() {
        assertEquals(82, BatteryBadgePolicy.percent(82, 100))
        assertEquals(50, BatteryBadgePolicy.percent(128, 256))
    }

    @Test
    fun `a missing or broken reading has no percentage`() {
        assertNull(BatteryBadgePolicy.percent(-1, 100))
        assertNull(BatteryBadgePolicy.percent(50, 0))
    }

    @Test
    fun `a level above the scale stops at 100`() {
        assertEquals(100, BatteryBadgePolicy.percent(120, 100))
    }

    @Test
    fun `charging wins over low, and low starts at 20`() {
        assertEquals(BatteryBadgePolicy.Tone.CHARGING, BatteryBadgePolicy.tone(5, charging = true))
        assertEquals(BatteryBadgePolicy.Tone.LOW, BatteryBadgePolicy.tone(20, charging = false))
        assertEquals(BatteryBadgePolicy.Tone.NORMAL, BatteryBadgePolicy.tone(21, charging = false))
    }
}
