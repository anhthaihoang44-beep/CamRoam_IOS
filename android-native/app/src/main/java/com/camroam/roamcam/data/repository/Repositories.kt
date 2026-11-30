package com.camroam.roamcam.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.camroam.roamcam.core.i18n.AppLanguage
import com.camroam.roamcam.core.utils.DailySeed
import com.camroam.roamcam.core.utils.HaversineCalc
import com.camroam.roamcam.data.model.Landmark
import com.camroam.roamcam.data.model.PassportStamp
import com.camroam.roamcam.data.model.PhotoRecord
import com.camroam.roamcam.data.model.Webcam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.roamDataStore by preferencesDataStore(name = "roamcam_prefs")

class LocalAssetDataSource(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private var cachedWebcams: List<Webcam> = emptyList()
    private var cachedLandmarks: List<Landmark> = emptyList()

    suspend fun loadWebcams(): List<Webcam> = withContext(Dispatchers.IO) {
        if (cachedWebcams.isNotEmpty()) return@withContext cachedWebcams
        val raw = context.assets.open("webcams.json").bufferedReader().use { it.readText() }
        cachedWebcams = json.decodeFromString<List<Webcam>>(raw)
        cachedWebcams
    }

    suspend fun loadLandmarks(): List<Landmark> = withContext(Dispatchers.IO) {
        if (cachedLandmarks.isNotEmpty()) return@withContext cachedLandmarks
        val raw = context.assets.open("landmarks.json").bufferedReader().use { it.readText() }
        cachedLandmarks = json.decodeFromString<List<Landmark>>(raw)
        cachedLandmarks
    }

    fun getByCategory(all: List<Webcam>, category: String): List<Webcam> {
        if (category.equals("All", ignoreCase = true)) return all
        return all.filter { it.category.equals(category, ignoreCase = true) }
    }

    fun getNearby(all: List<Webcam>, lat: Double, lng: Double, limit: Int = 10): List<Webcam> {
        return all.sortedBy { HaversineCalc.distanceKm(lat, lng, it.latitude, it.longitude) }
            .take(limit)
    }

    fun getDailyDiscovery(all: List<Landmark>): Landmark? {
        if (all.isEmpty()) return null
        return all[DailySeed.getDailyIndex(all.size)]
    }
}

class UserPreferencesRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_webcam_ids")
        val USE_MILES = booleanPreferencesKey("use_miles")
        val LANGUAGE = stringPreferencesKey("app_language")
        val STAMPS_JSON = stringPreferencesKey("passport_stamps_json")
        val PHOTOS_JSON = stringPreferencesKey("photo_history_json")
    }

    val favoriteIdsFlow: Flow<Set<String>> =
        context.roamDataStore.data.map { it[Keys.FAVORITES] ?: emptySet() }

    val useMilesFlow: Flow<Boolean> =
        context.roamDataStore.data.map { it[Keys.USE_MILES] ?: false }

    val languageFlow: Flow<AppLanguage> =
        context.roamDataStore.data.map { AppLanguage.fromCode(it[Keys.LANGUAGE] ?: "en") }

    val stampsFlow: Flow<List<PassportStamp>> =
        context.roamDataStore.data.map { prefs ->
            val raw = prefs[Keys.STAMPS_JSON].orEmpty()
            if (raw.isBlank()) emptyList()
            else runCatching { json.decodeFromString<List<PassportStamp>>(raw) }.getOrDefault(emptyList())
        }

    val photosFlow: Flow<List<PhotoRecord>> =
        context.roamDataStore.data.map { prefs ->
            val raw = prefs[Keys.PHOTOS_JSON].orEmpty()
            if (raw.isBlank()) emptyList()
            else runCatching { json.decodeFromString<List<PhotoRecord>>(raw) }.getOrDefault(emptyList())
        }

    suspend fun toggleFavorite(webcamId: String) {
        context.roamDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(webcamId)) {
                current.remove(webcamId)
            }
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun setUseMiles(useMiles: Boolean) {
        context.roamDataStore.edit { it[Keys.USE_MILES] = useMiles }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.roamDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveStamps(stamps: List<PassportStamp>) {
        context.roamDataStore.edit {
            it[Keys.STAMPS_JSON] = json.encodeToString(stamps)
        }
    }

    suspend fun addPhotoRecord(record: PhotoRecord) {
        context.roamDataStore.edit { prefs ->
            val raw = prefs[Keys.PHOTOS_JSON].orEmpty()
            val current = if (raw.isBlank()) emptyList()
            else runCatching { json.decodeFromString<List<PhotoRecord>>(raw) }.getOrDefault(emptyList())
            val updated = listOf(record) + current.take(99)
            prefs[Keys.PHOTOS_JSON] = json.encodeToString(updated)
        }
    }
}
