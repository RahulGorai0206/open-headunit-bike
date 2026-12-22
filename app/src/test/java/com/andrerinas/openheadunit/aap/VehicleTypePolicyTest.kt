package com.andrerinas.openheadunit.aap

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which vehicle this head unit claims to be, and why the microphone setting can override the user. */
class VehicleTypePolicyTest {

    @Test
    fun `a fresh install announces a motorcycle`() {
        assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.DEFAULT)
    }

    @Test
    fun `a motorcycle is the only type left to pick`() {
        assertEquals(listOf(VehicleTypePolicy.MOTORCYCLE), VehicleTypePolicy.SELECTABLE)
    }

    @Test
    fun `an old Car or Truck pick is announced as a motorcycle`() {
        listOf(true, false).forEach { mic ->
            assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.vehicleType(VehicleTypePolicy.CAR, mic))
            assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.vehicleType(VehicleTypePolicy.TRUCK, mic))
            assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.vehicleType(VehicleTypePolicy.MOTORCYCLE, mic))
        }
    }

    @Test
    fun `any stored value reads as a motorcycle`() {
        assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.sanitised(0))
        assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.sanitised(9))
        assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.vehicleType(0, true))
    }

    @Test
    fun `the picker maps both ways`() {
        VehicleTypePolicy.SELECTABLE.forEachIndexed { index, type ->
            assertEquals(index, VehicleTypePolicy.indexOf(type))
            assertEquals(type, VehicleTypePolicy.atIndex(index))
        }
        assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.atIndex(-1))
        assertEquals(VehicleTypePolicy.MOTORCYCLE, VehicleTypePolicy.atIndex(3))
    }

    @Test
    fun `the numbers are Android Auto's own`() {
        // Its enum is UNSPECIFIED, CAR, TRUCK, MOTORCYCLE. An absent field reads as a car, measured.
        assertEquals(1, VehicleTypePolicy.CAR)
        assertEquals(2, VehicleTypePolicy.TRUCK)
        assertEquals(3, VehicleTypePolicy.MOTORCYCLE)
    }

    @Test
    fun `the microphone never overrides the pick, since it is always a motorcycle`() {
        listOf(VehicleTypePolicy.CAR, VehicleTypePolicy.TRUCK, VehicleTypePolicy.MOTORCYCLE).forEach { type ->
            assertFalse(VehicleTypePolicy.isOverriddenByMicrophone(type, headUnitMicEnabled = false))
            assertFalse(VehicleTypePolicy.isOverriddenByMicrophone(type, headUnitMicEnabled = true))
        }
    }
}
