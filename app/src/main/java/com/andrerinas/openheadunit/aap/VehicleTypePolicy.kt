package com.andrerinas.openheadunit.aap

/**
 * What kind of vehicle this head unit says it is, in Android Auto's own numbering.
 *
 * The user picks this, but the microphone setting overrides it. A motorcycle is the only claim that
 * makes the phone record with its own microphone instead of asking for ours. It also matters for
 * connecting at all: the phone ships two car services, and the newer one aborts setup when a head
 * unit announces no microphone under any other type. Nothing tells us which one is running, so the
 * claim goes out either way.
 *
 * Pure: no Android, no logging.
 */
object VehicleTypePolicy {

    /** Android Auto's VEHICLE_TYPE_CAR. */
    const val CAR = 1

    /** Android Auto's VEHICLE_TYPE_TRUCK. */
    const val TRUCK = 2

    /** Android Auto's VEHICLE_TYPE_MOTORCYCLE. */
    const val MOTORCYCLE = 3

    /**
     * What a fresh install announces before the user picks. This fork is for two-wheelers, and the
     * phone chooses its routes by the announced type, so it starts as a motorcycle.
     */
    const val DEFAULT = MOTORCYCLE

    /** The types a user can choose. Bike fork: a motorcycle only; Car and Truck are removed. */
    val SELECTABLE = listOf(MOTORCYCLE)

    /** What to announce. A head unit that will not record has to claim a motorcycle. */
    fun vehicleType(selected: Int, headUnitMicEnabled: Boolean): Int =
        if (headUnitMicEnabled) sanitised(selected) else MOTORCYCLE

    /** True when the microphone setting sends a type other than the one picked, so the picker must say so. */
    fun isOverriddenByMicrophone(selected: Int, headUnitMicEnabled: Boolean): Boolean =
        vehicleType(selected, headUnitMicEnabled) != sanitised(selected)

    /** Any stored value reads as a motorcycle: an old Car or Truck pick included. */
    fun sanitised(vehicleType: Int): Int = if (vehicleType in SELECTABLE) vehicleType else MOTORCYCLE

    fun indexOf(vehicleType: Int): Int = SELECTABLE.indexOf(sanitised(vehicleType))

    fun atIndex(index: Int): Int = SELECTABLE.getOrElse(index) { MOTORCYCLE }
}
