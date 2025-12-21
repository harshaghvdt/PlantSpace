package `in`.theplantsprouts.plantspace.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Media quality options
 */
enum class MediaQuality {
    LOW,
    MEDIUM,
    HIGH;
    
    companion object {
        fun fromString(value: String): MediaQuality {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                MEDIUM
            }
        }
    }
    
    val label: String
        get() = when (this) {
            LOW -> "Low (Save Data)"
            MEDIUM -> "Medium"
            HIGH -> "High (Best Quality)"
        }
}

/**
 * Data storage settings data class
 */
data class DataStorageSettings(
    val dataSaverEnabled: Boolean = false,
    val mediaQualityWifi: MediaQuality = MediaQuality.HIGH,
    val mediaQualityCellular: MediaQuality = MediaQuality.MEDIUM,
    val downloadOverWifiOnly: Boolean = true,
    val autoDownloadImages: Boolean = true,
    val autoDownloadVideos: Boolean = false
) {
    val wifiQualityLabel: String = mediaQualityWifi.label
    val cellularQualityLabel: String = mediaQualityCellular.label
}

/**
 * DataStore for data storage preferences
 */
private val Context.dataStorageDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "data_storage_preferences"
)

class DataStoragePreferences(private val context: Context) {
    
    companion object {
        private val DATA_SAVER_KEY = booleanPreferencesKey("data_saver")
        private val QUALITY_WIFI_KEY = stringPreferencesKey("quality_wifi")
        private val QUALITY_CELLULAR_KEY = stringPreferencesKey("quality_cellular")
        private val DOWNLOAD_WIFI_ONLY_KEY = booleanPreferencesKey("download_wifi_only")
        private val AUTO_DOWNLOAD_IMAGES_KEY = booleanPreferencesKey("auto_download_images")
        private val AUTO_DOWNLOAD_VIDEOS_KEY = booleanPreferencesKey("auto_download_videos")
    }
    
    /**
     * Get data storage settings as Flow
     */
    val settings: Flow<DataStorageSettings> = context.dataStorageDataStore.data
        .map { preferences ->
            DataStorageSettings(
                dataSaverEnabled = preferences[DATA_SAVER_KEY] ?: false,
                mediaQualityWifi = MediaQuality.fromString(
                    preferences[QUALITY_WIFI_KEY] ?: MediaQuality.HIGH.name
                ),
                mediaQualityCellular = MediaQuality.fromString(
                    preferences[QUALITY_CELLULAR_KEY] ?: MediaQuality.MEDIUM.name
                ),
                downloadOverWifiOnly = preferences[DOWNLOAD_WIFI_ONLY_KEY] ?: true,
                autoDownloadImages = preferences[AUTO_DOWNLOAD_IMAGES_KEY] ?: true,
                autoDownloadVideos = preferences[AUTO_DOWNLOAD_VIDEOS_KEY] ?: false
            )
        }
    
    /**
     * Toggle data saver
     */
    suspend fun setDataSaverEnabled(enabled: Boolean) {
        context.dataStorageDataStore.edit { preferences ->
            preferences[DATA_SAVER_KEY] = enabled
        }
    }
    
    /**
     * Set media quality for WiFi
     */
    suspend fun setMediaQualityWifi(quality: MediaQuality) {
        context.dataStorageDataStore.edit { preferences ->
            preferences[QUALITY_WIFI_KEY] = quality.name
        }
    }
    
    /**
     * Set media quality for cellular
     */
    suspend fun setMediaQualityCellular(quality: MediaQuality) {
        context.dataStorageDataStore.edit { preferences ->
            preferences[QUALITY_CELLULAR_KEY] = quality.name
        }
    }
    
    /**
     * Set download over WiFi only
     */
    suspend fun setDownloadOverWifiOnly(wifiOnly: Boolean) {
        context.dataStorageDataStore.edit { preferences ->
            preferences[DOWNLOAD_WIFI_ONLY_KEY] = wifiOnly
        }
    }
    
    /**
     * Set auto-download images
     */
    suspend fun setAutoDownloadImages(autoDownload: Boolean) {
        context.dataStorageDataStore.edit { preferences ->
            preferences[AUTO_DOWNLOAD_IMAGES_KEY] = autoDownload
        }
    }
    
    /**
     * Set auto-download videos
     */
    suspend fun setAutoDownloadVideos(autoDownload: Boolean) {
        context.dataStorageDataStore.edit { preferences ->
            preferences[AUTO_DOWNLOAD_VIDEOS_KEY] = autoDownload
        }
    }
    
    /**
     * Reset to defaults
     */
    suspend fun resetToDefaults() {
        context.dataStorageDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
