package com.andrerinas.openheadunit.utils

/**
 * The volume lock on the projection screen: while it is on, every level stays where it was when it
 * was switched on. A volume key, a bump that presses one, the phone's own volume control or the
 * speed volume: whatever moves a level, it goes straight back.
 *
 * Pure: no Android, no logging.
 */
object VolumeLockPolicy {

    /** The level to put back, or null when [current] is already the held one or none was held. */
    fun restoreTo(held: Int?, current: Int): Int? = held?.takeIf { it != current }

    /** Volume keys do nothing while locked; any other key is not ours to judge. */
    fun dropsKey(locked: Boolean, isVolumeKey: Boolean): Boolean = locked && isVolumeKey
}
