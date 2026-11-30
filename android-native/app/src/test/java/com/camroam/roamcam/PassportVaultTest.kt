package com.camroam.roamcam

import com.camroam.roamcam.data.model.PassportStamp
import com.camroam.roamcam.data.model.StampSource
import com.camroam.roamcam.data.repository.PassportVault
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PassportVaultTest {
    @Test
    fun unlockNewAndRevisitTracksVisits() {
        val vault = PassportVault()
        assertEquals(0, vault.totalUnlocked)

        val first = vault.unlock(
            landmarkId = "lm-01",
            title = "Eiffel Tower",
            city = "Paris",
            country = "France",
            source = StampSource.roam360,
            badgeIcon = "tower"
        )
        assertTrue(first)
        assertEquals(1, vault.totalUnlocked)
        assertEquals(1, vault.getStamp("lm-01")?.visitCount)

        val second = vault.unlock(
            landmarkId = "lm-01",
            title = "Eiffel Tower",
            city = "Paris",
            country = "France",
            source = StampSource.gpsCameraCapture
        )
        assertFalse(second)
        assertEquals(1, vault.totalUnlocked)
        val updated = vault.getStamp("lm-01")
        assertNotNull(updated)
        assertEquals(2, updated?.visitCount)
        assertEquals(StampSource.gpsCameraCapture, updated?.source)
    }

    @Test
    fun serializesAndDeserializesStamp() {
        val original = PassportStamp(
            landmarkId = "lm-03",
            title = "Shibuya Crossing",
            city = "Tokyo",
            country = "Japan",
            unlockedAtEpochMs = 1793352000000L,
            source = StampSource.gpsCameraCapture,
            badgeIcon = "crossing",
            visitCount = 5
        )
        val encoded = Json.encodeToString(original)
        val decoded = Json.decodeFromString<PassportStamp>(encoded)
        assertEquals(original, decoded)
    }
}
