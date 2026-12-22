package com.andrerinas.openheadunit.aap

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The corner buttons beside the notch. */
class NotchCornerPolicyTest {

    // The POCO F1 in landscape, notch on the left: a 1080 px edge, an 86 px strip, notch 270..810.
    private fun poco() = NotchCornerPolicy.slots(
        length = 1080, band = 86, notchStart = 270, notchEnd = 810,
        margin = 8, minBand = 55, minSize = 110, maxSize = 242
    )

    @Test
    fun `both corners of the POCO F1 get a button clear of the notch`() {
        val slots = poco()
        assertNotNull(slots)
        val (first, second) = slots!!
        assertEquals(70, first.depth)
        assertEquals(8 + (254 - 242) / 2, first.start)
        assertEquals(242, first.size)
        assertEquals(810 + 8 + (254 - 242) / 2, second.start)
        assertTrue(first.start + first.size <= 270 - 8)
        assertTrue(second.start >= 810 + 8)
    }

    @Test
    fun `a strip too thin for a finger gets no buttons`() {
        assertNull(NotchCornerPolicy.slots(1080, 40, 270, 810, 8, 55, 110, 242))
    }

    @Test
    fun `a notch with no room beside it gets no buttons`() {
        assertNull(NotchCornerPolicy.slots(1080, 86, 60, 810, 8, 55, 110, 242))
    }
}
