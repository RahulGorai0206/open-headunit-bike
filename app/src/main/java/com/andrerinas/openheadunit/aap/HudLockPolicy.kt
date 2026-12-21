package com.andrerinas.openheadunit.aap

/**
 * The projection pill's lock: while it is on, the screen takes no touch at all, so nothing reaches
 * Android Auto or this screen's own buttons and gestures. The one exception is the lock button, so
 * the screen can be unlocked again.
 *
 * Decided once per gesture, at its first finger, so a gesture that started on the lock button ends
 * there and one that started elsewhere stays blocked to its last finger.
 *
 * Pure: no Android, no logging.
 */
object HudLockPolicy {

    enum class Owner {
        /** Not locked: the touch goes where it always went. */
        NORMAL,
        /** Locked, and the gesture began on the lock button: only that button gets it. */
        LOCK_BUTTON,
        /** Locked: the touch is dropped. */
        BLOCKED
    }

    fun owner(locked: Boolean, downOnLockButton: Boolean): Owner = when {
        !locked -> Owner.NORMAL
        downOnLockButton -> Owner.LOCK_BUTTON
        else -> Owner.BLOCKED
    }

    /** A second finger during an unlock tap must not reach what lies under it. */
    fun passToLockButton(pointerCount: Int): Boolean = pointerCount == 1
}
