package com.camroam.roamcam.data.repository

import com.camroam.roamcam.data.model.PassportStamp
import com.camroam.roamcam.data.model.StampSource

/**
 * Repository managing landmark passport stamps.
 * Unlocking a brand-new landmark returns true; revisiting increments visitCount and returns false.
 */
class PassportVault(initialStamps: List<PassportStamp> = emptyList()) {
    private val stamps = LinkedHashMap<String, PassportStamp>()

    init {
        initialStamps.forEach { stamps[it.landmarkId] = it }
    }

    fun unlock(
        landmarkId: String,
        title: String,
        city: String,
        country: String,
        source: StampSource,
        badgeIcon: String = "landmark",
        nowEpochMs: Long = System.currentTimeMillis()
    ): Boolean {
        val existing = stamps[landmarkId]
        if (existing != null) {
            stamps[landmarkId] = existing.copy(
                visitCount = existing.visitCount + 1,
                unlockedAtEpochMs = nowEpochMs,
                source = source
            )
            return false
        }
        stamps[landmarkId] = PassportStamp(
            landmarkId = landmarkId,
            title = title,
            city = city,
            country = country,
            unlockedAtEpochMs = nowEpochMs,
            source = source,
            badgeIcon = badgeIcon,
            visitCount = 1
        )
        return true
    }

    fun isUnlocked(landmarkId: String): Boolean = stamps.containsKey(landmarkId)

    fun getStamp(landmarkId: String): PassportStamp? = stamps[landmarkId]

    fun getAllStamps(): List<PassportStamp> =
        stamps.values.sortedByDescending { it.unlockedAtEpochMs }

    val totalUnlocked: Int
        get() = stamps.size

    fun getTotalVisits(): Int = stamps.values.sumOf { it.visitCount }

    fun replaceAll(initialStamps: List<PassportStamp>) {
        stamps.clear()
        initialStamps.forEach { stamps[it.landmarkId] = it }
    }

    fun clear() {
        stamps.clear()
    }
}
