package com.andrerinas.openheadunit.main.settings

/**
 * Bike fork: the settings that only make sense in a car are taken out of the Settings screen.
 * Their values are pinned off in [com.andrerinas.openheadunit.utils.Settings], so a hidden setting
 * cannot stay on from an old install or a backup.
 *
 * Pure: no Android, no logging.
 */
object BikeSettingsPolicy {

    /** Rows of the main Settings list that are removed. */
    val REMOVED_ROWS = setOf(
        // Apple CarPlay, and the platform switch that would bring it back.
        "projectionPlatform",
        "carPlay", "carPlayBoxEnabled", "carPlayNative", "carPlayNativeEnabled", "carPlayNativeStatus",
        "carPlayIdentityImport", "carPlayWirelessLink", "carPlayNetworkSsid", "carPlayNetworkPassword",
        "carPlayBluetoothAddress",
        // Car stereo integration.
        "deviceSpecificSettings", "oemAppManagement", "attachHwDspEqualizer", "enableRotary",
    )

    /**
     * The list without the removed rows, and without a section header left with nothing under it.
     * [idOf] gives a row's id and [isHeader] says whether it starts a section.
     */
    fun <T> visible(items: List<T>, idOf: (T) -> String, isHeader: (T) -> Boolean): List<T> {
        val kept = items.filterNot { idOf(it) in REMOVED_ROWS }
        return kept.filterIndexed { index, item ->
            if (!isHeader(item)) return@filterIndexed true
            val next = kept.getOrNull(index + 1)
            next != null && !isHeader(next)
        }
    }
}
