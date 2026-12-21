package com.andrerinas.openheadunit.utils

/**
 * The home's Disconnect all: stop the search and switch WiFi and Bluetooth off.
 *
 * From API 29 an app may not switch WiFi, and from API 33 not Bluetooth, so the switch goes through
 * [OemAppManager]'s routes (root, or this unit's own ADB). With neither, the user does it by hand.
 *
 * Pure: no Android, no logging.
 */
object RadioShutdownPolicy {

    /** `svc` is the shell's own switch for both radios; the second runs even if the first fails. */
    const val COMMAND = "svc wifi disable; svc bluetooth disable"

    enum class Radio { WIFI, BLUETOOTH }

    sealed class Outcome {
        /** Both radios are off. */
        object AllOff : Outcome()

        /** The command ran, but these radios still read as on. */
        data class StillOn(val radios: List<Radio>) : Outcome()

        /** No root and no local ADB: only the user can switch them. */
        object NoRoute : Outcome()
    }

    /** What happened, from whether a privileged route existed and what the radios read afterwards. */
    fun outcome(routeAvailable: Boolean, wifiOn: Boolean, bluetoothOn: Boolean): Outcome {
        if (!routeAvailable) return Outcome.NoRoute
        val on = buildList {
            if (wifiOn) add(Radio.WIFI)
            if (bluetoothOn) add(Radio.BLUETOOTH)
        }
        return if (on.isEmpty()) Outcome.AllOff else Outcome.StillOn(on)
    }
}
