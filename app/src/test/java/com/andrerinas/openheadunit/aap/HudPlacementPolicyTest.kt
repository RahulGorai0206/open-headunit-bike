package com.andrerinas.openheadunit.aap

import org.junit.Assert.assertEquals
import org.junit.Test

/** Where the projection pill sits, as a share of the free space. */
class HudPlacementPolicyTest {

    @Test
    fun `the default is the middle`() {
        assertEquals(500f, HudPlacementPolicy.offset(HudPlacementPolicy.DEFAULT_X, 1000), 0.001f)
    }

    @Test
    fun `a spot survives a resize as the same share`() {
        val share = HudPlacementPolicy.share(250f, 1000)
        assertEquals(500f, HudPlacementPolicy.offset(share, 2000), 0.001f)
    }

    @Test
    fun `nothing lands off the edge`() {
        assertEquals(1f, HudPlacementPolicy.share(1500f, 1000), 0.001f)
        assertEquals(0f, HudPlacementPolicy.share(-20f, 1000), 0.001f)
        assertEquals(0f, HudPlacementPolicy.offset(0.7f, 0), 0.001f)
    }
}
