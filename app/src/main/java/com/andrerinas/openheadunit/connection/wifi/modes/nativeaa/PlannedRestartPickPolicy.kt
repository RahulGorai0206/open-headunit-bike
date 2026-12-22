package com.andrerinas.openheadunit.connection.wifi.modes.nativeaa

/**
 * With driver selection on "ask every time" (ALWAYS), the wake loop waits for the user to pick a
 * phone. That is right for a fresh connection, but wrong after the app itself ended a session to
 * bring it straight back (a settings restart: rotating the screen, a vehicle type change, Save):
 * nobody is asked, the 20 s reconnect window runs out, and the screen falls back to the home.
 *
 * Inside that window the phone that was just connected is the pick. Pure: no Android, no logging.
 */
object PlannedRestartPickPolicy {

    /** The phone to wake without asking, or null to keep waiting for the user's pick. */
    fun autoPick(
        mode: NativeDriverSelectionPolicy.Mode,
        pendingPick: String?,
        settingsRestartActive: Boolean,
        lastPhones: List<String>,
    ): String? = when {
        mode != NativeDriverSelectionPolicy.Mode.ALWAYS -> null
        pendingPick != null -> null
        !settingsRestartActive -> null
        else -> lastPhones.firstOrNull { it.isNotBlank() }
    }
}
