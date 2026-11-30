package com.camroam.roamcam

import com.camroam.roamcam.core.utils.CoordFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class CoordFormatterTest {
    @Test
    fun formatsNorthernAndWesternCoordinates() {
        assertEquals("40.7484° N, 73.9857° W", CoordFormatter.format(40.7484, -73.9857))
    }

    @Test
    fun formatsSouthernAndEasternCoordinates() {
        assertEquals("33.8568° S, 151.2153° E", CoordFormatter.format(-33.8568, 151.2153))
    }

    @Test
    fun formatsNorthernAndEasternCoordinates() {
        assertEquals("21.0285° N, 105.8542° E", CoordFormatter.format(21.0285, 105.8542))
    }

    @Test
    fun formatsSouthernAndWesternCoordinates() {
        assertEquals("22.9711° S, 43.1822° W", CoordFormatter.format(-22.9711, -43.1822))
    }

    @Test
    fun handlesZeroOriginAndCustomDecimals() {
        assertEquals("0.0000° N, 0.0000° E", CoordFormatter.format(0.0, 0.0))
        assertEquals("40.75° N, 73.99° W", CoordFormatter.format(40.748412, -73.985734, decimals = 2))
    }

    @Test
    fun formatsHeadingsAcrossCompass() {
        assertEquals("0° N", CoordFormatter.formatHeading(0.0))
        assertEquals("0° N", CoordFormatter.formatHeading(360.0))
        assertEquals("90° E", CoordFormatter.formatHeading(90.0))
        assertEquals("180° S", CoordFormatter.formatHeading(180.0))
        assertEquals("270° W", CoordFormatter.formatHeading(270.0))
        assertEquals("76° ENE", CoordFormatter.formatHeading(76.0))
    }
}
