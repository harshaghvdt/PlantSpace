package `in`.theplantsprouts.plantspace

import android.app.Application
import com.google.android.libraries.places.api.Places
import com.google.crypto.tink.aead.AeadConfig

/**
 * Application class for PlantSpace
 * Initializes app-wide services and configurations
 */
class PlantSpaceApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Google Tink for E2EE
        try {
            AeadConfig.register()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Initialize Places API
        // Note: API Key is read from Manifest automatically by the SDK
        if (!Places.isInitialized()) {
            try {
                val apiKey = packageManager.getApplicationInfo(packageName, android.content.pm.PackageManager.GET_META_DATA).metaData.getString("com.google.android.geo.API_KEY")
                if (!apiKey.isNullOrBlank()) {
                    Places.initialize(applicationContext, apiKey)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
