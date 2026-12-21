package com.andrerinas.openheadunit.aap

/**
 * The battery badge on the projection screen: this unit's own charge, which Android Auto never
 * shows, since its status bar is the phone's.
 *
 * Pure: no Android, no logging.
 */
object BatteryBadgePolicy {

    /** At or below this the badge turns red. */
    const val LOW_PERCENT = 20

    enum class Tone { NORMAL, LOW, CHARGING }

    /** The percentage from ACTION_BATTERY_CHANGED's level and scale, or null when it has none. */
    fun percent(level: Int, scale: Int): Int? {
        if (level < 0 || scale <= 0) return null
        return ((level * 100f) / scale).toInt().coerceIn(0, 100)
    }

    fun tone(percent: Int, charging: Boolean): Tone = when {
        charging -> Tone.CHARGING
        percent <= LOW_PERCENT -> Tone.LOW
        else -> Tone.NORMAL
    }
}
