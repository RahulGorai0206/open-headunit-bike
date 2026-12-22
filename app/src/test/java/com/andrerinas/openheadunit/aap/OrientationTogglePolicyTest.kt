package com.andrerinas.openheadunit.aap

import com.andrerinas.openheadunit.utils.Settings.ScreenOrientation
import org.junit.Assert.assertEquals
import org.junit.Test

/** The notch corner's rotate button. */
class OrientationTogglePolicyTest {

    @Test
    fun `a fixed shape flips to the other one`() {
        assertEquals(ScreenOrientation.PORTRAIT, OrientationTogglePolicy.next(ScreenOrientation.LANDSCAPE, shownLandscape = true))
        assertEquals(ScreenOrientation.PORTRAIT, OrientationTogglePolicy.next(ScreenOrientation.LANDSCAPE_REVERSE, shownLandscape = true))
        assertEquals(ScreenOrientation.LANDSCAPE, OrientationTogglePolicy.next(ScreenOrientation.PORTRAIT, shownLandscape = false))
        assertEquals(ScreenOrientation.LANDSCAPE, OrientationTogglePolicy.next(ScreenOrientation.PORTRAIT_REVERSE, shownLandscape = false))
    }

    @Test
    fun `Auto and System flip from the shape on screen`() {
        assertEquals(ScreenOrientation.PORTRAIT, OrientationTogglePolicy.next(ScreenOrientation.AUTO, shownLandscape = true))
        assertEquals(ScreenOrientation.LANDSCAPE, OrientationTogglePolicy.next(ScreenOrientation.SYSTEM, shownLandscape = false))
    }

    @Test
    fun `two taps come back to a fixed landscape`() {
        val once = OrientationTogglePolicy.next(ScreenOrientation.LANDSCAPE, shownLandscape = true)
        assertEquals(ScreenOrientation.LANDSCAPE, OrientationTogglePolicy.next(once, shownLandscape = false))
    }
}
