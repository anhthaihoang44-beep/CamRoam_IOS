package com.camroam.roamcam.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Webcam(
    val id: String = "unknown",
    val title: String = "Unnamed Webcam",
    val city: String = "Unknown City",
    val country: String = "Unknown Country",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val thumbnailUrl: String = "",
    val streamUrl: String = "",
    val category: String = "General",
    val isHot: Boolean = false,
    val timezone: String = "UTC"
)

@Serializable
data class Landmark(
    val id: String = "",
    val name: String = "Landmark",
    val city: String = "",
    val country: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val category: String = "Historic",
    val thumbnailUrl: String = "",
    val panorama360Url: String = "",
    val badgeIcon: String = "landmark",
    val description: String = ""
)

@Serializable
enum class StampSource {
    liveWebcamView,
    gpsCameraCapture,
    roam360,
    manualDiscovery
}

@Serializable
data class PassportStamp(
    val landmarkId: String,
    val title: String,
    val city: String,
    val country: String,
    val unlockedAtEpochMs: Long,
    val source: StampSource = StampSource.manualDiscovery,
    val badgeIcon: String = "landmark",
    val visitCount: Int = 1
)

@Serializable
data class PhotoRecord(
    val id: String,
    val filePath: String,
    val address: String,
    val coordinates: String,
    val latitude: Double?,
    val longitude: Double?,
    val capturedAtEpochMs: Long,
    val overlayStyle: String
)
