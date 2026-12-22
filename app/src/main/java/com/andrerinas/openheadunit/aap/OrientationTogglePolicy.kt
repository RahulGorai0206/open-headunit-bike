package com.andrerinas.openheadunit.aap

import com.andrerinas.openheadunit.utils.Settings

/**
 * The notch corner's rotate button: one tap swaps the projection between portrait and landscape.
 *
 * Pure: no Android, no logging.
 */
object OrientationTogglePolicy {

    /**
     * The orientation to switch to. A fixed setting flips to the other shape; Auto and System
     * flip from the shape the screen is in now ([shownLandscape]).
     */
    fun next(current: Settings.ScreenOrientation, shownLandscape: Boolean): Settings.ScreenOrientation {
        val landscapeNow = when (current) {
            Settings.ScreenOrientation.LANDSCAPE, Settings.ScreenOrientation.LANDSCAPE_REVERSE -> true
            Settings.ScreenOrientation.PORTRAIT, Settings.ScreenOrientation.PORTRAIT_REVERSE -> false
            Settings.ScreenOrientation.AUTO, Settings.ScreenOrientation.SYSTEM -> shownLandscape
        }
        return if (landscapeNow) Settings.ScreenOrientation.PORTRAIT else Settings.ScreenOrientation.LANDSCAPE
    }
}
