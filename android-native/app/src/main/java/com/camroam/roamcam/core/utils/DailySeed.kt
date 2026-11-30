package com.camroam.roamcam.core.utils

import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs

/**
 * Deterministic daily discovery selector using DJB2 hash on YYYY-MM-DD.
 */
object DailySeed {
    fun getDailyIndex(totalCount: Int, date: LocalDate = LocalDate.now()): Int {
        if (totalCount <= 0) return 0
        val dayKey = getDateKey(date)
        var hash = 5381L
        for (ch in dayKey) {
            hash = ((hash shl 5) + hash) + ch.code.toLong()
        }
        return (abs(hash) % totalCount.toLong()).toInt()
    }

    fun getDateKey(date: LocalDate = LocalDate.now()): String {
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            date.year,
            date.monthValue,
            date.dayOfMonth
        )
    }
}
