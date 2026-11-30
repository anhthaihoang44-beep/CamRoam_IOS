package com.camroam.roamcam

import com.camroam.roamcam.core.utils.GeoPoint
import com.camroam.roamcam.core.utils.HaversineCalc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HaversineCalcTest {
    @Test
    fun calculatesHanoiToHcmcAccurately() {
        val dist = HaversineCalc.distanceKm(21.0285, 105.8542, 10.8231, 106.6297)
        assertTrue(dist > 1130.0 && dist < 1150.0)
    }

    @Test
    fun calculatesLondonToParisAccurately() {
        val dist = HaversineCalc.distanceKm(51.5074, -0.1278, 48.8566, 2.3522)
        assertTrue(dist > 340.0 && dist < 350.0)
    }

    @Test
    fun samePointReturnsZero() {
        assertEquals(0.0, HaversineCalc.distanceKm(40.7128, -74.0060, 40.7128, -74.0060), 0.0001)
    }

    @Test
    fun convertsAndSumsMultiPointRoute() {
        val p1 = GeoPoint(21.0285, 105.8542)
        val p2 = GeoPoint(16.0544, 108.2022)
        val p3 = GeoPoint(10.8231, 106.6297)
        val total = HaversineCalc.routeDistanceKm(listOf(p1, p2, p3))
        val leg1 = HaversineCalc.distanceKm(p1.latitude, p1.longitude, p2.latitude, p2.longitude)
        val leg2 = HaversineCalc.distanceKm(p2.latitude, p2.longitude, p3.latitude, p3.longitude)

        assertEquals(leg1 + leg2, total, 0.001)
        assertEquals(0.0, HaversineCalc.routeDistanceKm(listOf(p1)), 0.0001)
        assertEquals("1234.6 km", HaversineCalc.format(1234.56, inMiles = false, decimals = 1))
        assertEquals("62.1 mi", HaversineCalc.format(100.0, inMiles = true, decimals = 1))
    }
}
