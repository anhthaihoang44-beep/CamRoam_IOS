package com.camroam.roamcam

import com.camroam.roamcam.core.utils.DailySeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailySeedTest {
    @Test
    fun sameDateReturnsIdenticalIndex() {
        val date = LocalDate.of(2026, 10, 29)
        val i1 = DailySeed.getDailyIndex(60, date)
        val i2 = DailySeed.getDailyIndex(60, date)
        val i3 = DailySeed.getDailyIndex(60, date)
        assertEquals(i1, i2)
        assertEquals(i2, i3)
    }

    @Test
    fun dailyIndexIsAlwaysWithinRange() {
        for (day in 1..30) {
            val idx = DailySeed.getDailyIndex(60, LocalDate.of(2026, 10, day))
            assertTrue(idx in 0 until 60)
        }
    }

    @Test
    fun formatsDateKeyAndHandlesNonPositiveTotal() {
        assertEquals("2026-05-04", DailySeed.getDateKey(LocalDate.of(2026, 5, 4)))
        assertEquals(0, DailySeed.getDailyIndex(0))
        assertEquals(0, DailySeed.getDailyIndex(-5))
    }
}
