package com.camroam.roamcam.core.utils

import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoPoint(val latitude: Double, val longitude: Double)

/**
 * Great-circle distance calculator using the Haversine formula.
 */
object HaversineCalc {
    const val EARTH_RADIUS_KM = 6371.0
    const val EARTH_RADIUS_MILES = 3958.756
    const val KM_TO_MILES_RATIO = 0.621371

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = degreesToRadians(lat2 - lat1)
        val dLon = degreesToRadians(lon2 - lon1)
        val rLat1 = degreesToRadians(lat1)
        val rLat2 = degreesToRadians(lat2)

        val a = sin(dLat / 2) * sin(dLat / 2) +
            sin(dLon / 2) * sin(dLon / 2) * cos(rLat1) * cos(rLat2)
        val c = 2 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return EARTH_RADIUS_KM * c
    }

    fun distanceMiles(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        return distanceKm(lat1, lon1, lat2, lon2) * KM_TO_MILES_RATIO
    }

    fun routeDistanceKm(points: List<GeoPoint>): Double {
        if (points.size < 2) return 0.0
        var total = 0.0
        for (i in 0 until points.size - 1) {
            total += distanceKm(
                points[i].latitude,
                points[i].longitude,
                points[i + 1].latitude,
                points[i + 1].longitude
            )
        }
        return total
    }

    fun toMiles(km: Double): Double = km * KM_TO_MILES_RATIO

    fun toKm(miles: Double): Double = miles / KM_TO_MILES_RATIO

    fun format(distanceKm: Double, inMiles: Boolean = false, decimals: Int = 1): String {
        val value = if (inMiles) toMiles(distanceKm) else distanceKm
        val unit = if (inMiles) "mi" else "km"
        return String.format(Locale.US, "%.${decimals}f $unit", value)
    }

    private fun degreesToRadians(degrees: Double): Double = degrees * (PI / 180.0)
}
