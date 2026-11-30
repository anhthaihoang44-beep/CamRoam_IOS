package com.camroam.roamcam.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.camroam.roamcam.RoamCamApp
import com.camroam.roamcam.core.i18n.AppLanguage
import com.camroam.roamcam.core.services.LocationHelper
import com.camroam.roamcam.data.model.Landmark
import com.camroam.roamcam.data.model.PassportStamp
import com.camroam.roamcam.data.model.PhotoRecord
import com.camroam.roamcam.data.model.StampSource
import com.camroam.roamcam.data.model.Webcam
import com.camroam.roamcam.data.repository.PassportVault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LiveFeedUiState(
    val allWebcams: List<Webcam> = emptyList(),
    val filteredWebcams: List<Webcam> = emptyList(),
    val nearbyWebcams: List<Webcam> = emptyList(),
    val selectedCategory: String = "All",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class RoamUiState(
    val landmarks: List<Landmark> = emptyList(),
    val dailyDiscovery: Landmark? = null,
    val stamps: List<PassportStamp> = emptyList(),
    val isLoading: Boolean = true
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RoamCamApp
    private val dataSource = app.assetDataSource
    private val prefsRepo = app.preferencesRepository
    private val passportVault = PassportVault()

    private val _liveState = MutableStateFlow(LiveFeedUiState())
    val liveState: StateFlow<LiveFeedUiState> = _liveState.asStateFlow()

    private val _roamState = MutableStateFlow(RoamUiState())
    val roamState: StateFlow<RoamUiState> = _roamState.asStateFlow()

    val favoriteIds: StateFlow<Set<String>> = prefsRepo.favoriteIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val useMiles: StateFlow<Boolean> = prefsRepo.useMilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val language: StateFlow<AppLanguage> = prefsRepo.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLanguage.EN)

    val photoHistory: StateFlow<List<PhotoRecord>> = prefsRepo.photosFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            _liveState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val webcams = dataSource.loadWebcams()
                val landmarks = dataSource.loadLandmarks()
                val savedStamps = prefsRepo.stampsFlow.first()
                passportVault.replaceAll(savedStamps)

                val selectedCat = _liveState.value.selectedCategory
                val userZone = java.time.ZoneId.systemDefault().id
                val regionPrefix = userZone.substringBefore("/", "Asia")
                val fallbackNearby = webcams
                    .sortedByDescending {
                        when {
                            it.timezone == userZone -> 2
                            it.timezone.startsWith(regionPrefix) -> 1
                            else -> 0
                        }
                    }
                    .take(10)
                _liveState.value = LiveFeedUiState(
                    allWebcams = webcams,
                    filteredWebcams = dataSource.getByCategory(webcams, selectedCat),
                    nearbyWebcams = fallbackNearby,
                    selectedCategory = selectedCat,
                    isLoading = false
                )
                _roamState.value = RoamUiState(
                    landmarks = landmarks,
                    dailyDiscovery = dataSource.getDailyDiscovery(landmarks),
                    stamps = passportVault.getAllStamps(),
                    isLoading = false
                )
            }.onFailure { err ->
                _liveState.update {
                    it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Failed to load assets")
                }
                _roamState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun refreshNearbyFromGps() {
        viewModelScope.launch {
            val point = LocationHelper.getCurrentLocation(app) ?: return@launch
            val all = _liveState.value.allWebcams
            if (all.isNotEmpty()) {
                _liveState.update {
                    it.copy(nearbyWebcams = dataSource.getNearby(all, point.latitude, point.longitude, limit = 10))
                }
            }
        }
    }

    fun selectCategory(category: String) {
        _liveState.update { current ->
            current.copy(
                selectedCategory = category,
                filteredWebcams = dataSource.getByCategory(current.allWebcams, category)
            )
        }
    }

    fun toggleFavorite(webcamId: String) {
        viewModelScope.launch { prefsRepo.toggleFavorite(webcamId) }
    }

    fun setUseMiles(miles: Boolean) {
        viewModelScope.launch { prefsRepo.setUseMiles(miles) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun unlockStamp(landmark: Landmark, source: StampSource): Boolean {
        val isNew = passportVault.unlock(
            landmarkId = landmark.id,
            title = landmark.name,
            city = landmark.city,
            country = landmark.country,
            source = source,
            badgeIcon = landmark.badgeIcon
        )
        val updated = passportVault.getAllStamps()
        _roamState.update { it.copy(stamps = updated) }
        viewModelScope.launch { prefsRepo.saveStamps(updated) }
        return isNew
    }

    fun savePhotoRecord(record: PhotoRecord) {
        viewModelScope.launch { prefsRepo.addPhotoRecord(record) }
    }

    fun findWebcamById(id: String?): Webcam? =
        _liveState.value.allWebcams.firstOrNull { it.id == id } ?: _liveState.value.allWebcams.firstOrNull()

    fun findLandmarkById(id: String?): Landmark? =
        _roamState.value.landmarks.firstOrNull { it.id == id } ?: _roamState.value.landmarks.firstOrNull()
}
