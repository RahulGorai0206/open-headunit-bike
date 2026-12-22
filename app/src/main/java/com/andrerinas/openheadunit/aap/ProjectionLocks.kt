package com.andrerinas.openheadunit.aap

import com.andrerinas.openheadunit.utils.AppLog
import com.andrerinas.openheadunit.utils.VolumeLock

/**
 * The projection screen's locks, kept outside the screen so a rebuilt screen (rotation, coming
 * back from the home) keeps them, and cleared when a new Android Auto session starts, so every
 * session starts unlocked.
 */
object ProjectionLocks {

    /** The touch lock: no touch but the lock button's own reaches anything ([HudLockPolicy]). */
    @Volatile
    var touchLocked: Boolean = false

    /** Called at service discovery, the first thing a new session does. */
    fun newSession() {
        if (touchLocked || VolumeLock.isLocked) AppLog.i("ProjectionLocks: new session, touch and volume unlocked")
        touchLocked = false
        VolumeLock.unlock()
    }
}
