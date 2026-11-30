package com.camroam.roamcam

import android.app.Application
import com.camroam.roamcam.data.repository.LocalAssetDataSource
import com.camroam.roamcam.data.repository.UserPreferencesRepository
import org.osmdroid.config.Configuration
import java.io.File

class RoamCamApp : Application() {
    lateinit var assetDataSource: LocalAssetDataSource
        private set
    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        assetDataSource = LocalAssetDataSource(this)
        preferencesRepository = UserPreferencesRepository(this)

        // Configure OSMDroid tile cache inside app cacheDir so no external storage permission is required.
        val osmConfig = Configuration.getInstance()
        osmConfig.userAgentValue = packageName
        osmConfig.osmdroidBasePath = File(cacheDir, "osmdroid").apply { mkdirs() }
        osmConfig.osmdroidTileCache = File(osmConfig.osmdroidBasePath, "tiles").apply { mkdirs() }
    }
}
