package com.camroam.roamcam.core.utils

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Formats geographic coordinates and compass headings into human-readable strings.
 */
object CoordFormatter {
    fun format(latitude: Double, longitude: Double, decimals: Int = 4): String {
        return "${formatLat(latitude, decimals)}, ${formatLng(longitude, decimals)}"
    }

    fun formatLat(latitude: Double, decimals: Int = 4): String {
        val dir = if (latitude >= 0) "N" else "S"
        val value = String.format(Locale.US, "%.${decimals}f", abs(latitude))
        return "$value° $dir"
    }

    fun formatLng(longitude: Double, decimals: Int = 4): String {
        val dir = if (longitude >= 0) "E" else "W"
        val value = String.format(Locale.US, "%.${decimals}f", abs(longitude))
        return "$value° $dir"
    }

    fun formatHeading(degrees: Double): String {
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val directions = listOf(
            "N", "NNE", "NE", "ENE",
            "E", "ESE", "SE", "SSE",
            "S", "SSW", "SW", "WSW",
            "W", "WNW", "NW", "NNW"
        )
        val index = (floor((normalized + 11.25) / 22.5).toInt()) % 16
        return "${normalized.roundToInt()}° ${directions[index]}"
    }
}
