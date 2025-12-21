package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.preferences.DataStoragePreferences
import `in`.theplantsprouts.plantspace.data.preferences.DataStorageSettings
import `in`.theplantsprouts.plantspace.data.preferences.MediaQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Storage breakdown data
 */
data class StorageBreakdown(
    val images: Long = 0,
    val videos: Long = 0,
    val messages: Long = 0,
    val cache: Long = 0,
    val total: Long = 0
)

/**
 * ViewModel for data storage settings
 */
class DataStorageViewModel(
    private val context: Context,
    private val dataStoragePreferences: DataStoragePreferences
) : ViewModel() {
    
    val settings = dataStoragePreferences.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DataStorageSettings()
        )
    
    private val _storageBreakdown = MutableStateFlow(StorageBreakdown())
    val storageBreakdown = _storageBreakdown.asStateFlow()
    
    init {
        calculateStorageUsage()
    }
    
    /**
     * Toggle data saver
     */
    fun toggleDataSaver(enabled: Boolean) {
        viewModelScope.launch {
            dataStoragePreferences.setDataSaverEnabled(enabled)
        }
    }
    
    /**
     * Set media quality for WiFi
     */
    fun setMediaQualityWifi(quality: MediaQuality) {
        viewModelScope.launch {
            dataStoragePreferences.setMediaQualityWifi(quality)
        }
    }
    
    /**
     * Set media quality for cellular
     */
    fun setMediaQualityCellular(quality: MediaQuality) {
        viewModelScope.launch {
            dataStoragePreferences.setMediaQualityCellular(quality)
        }
    }
    
    /**
     * Toggle download over WiFi only
     */
    fun toggleDownloadWifiOnly(wifiOnly: Boolean) {
        viewModelScope.launch {
            dataStoragePreferences.setDownloadOverWifiOnly(wifiOnly)
        }
    }
    
    /**
     * Toggle auto-download images
     */
    fun toggleAutoDownloadImages(autoDownload: Boolean) {
        viewModelScope.launch {
            dataStoragePreferences.setAutoDownloadImages(autoDownload)
        }
    }
    
    /**
     * Toggle auto-download videos
     */
    fun toggleAutoDownloadVideos(autoDownload: Boolean) {
        viewModelScope.launch {
            dataStoragePreferences.setAutoDownloadVideos(autoDownload)
        }
    }
    
    /**
     * Calculate storage usage breakdown
     */
    private fun calculateStorageUsage() {
        viewModelScope.launch {
            try {
                val cacheDir = context.cacheDir
                val cache = cacheDir.walkTopDown()
                    .filter { it.isFile }
                    .map { it.length() }
                    .sum() / (1024 * 1024) // Convert to MB
                
                // TODO: Calculate images, videos, messages from app storage
                val images = 0L
                val videos = 0L
                val messages = 0L
                
                _storageBreakdown.value = StorageBreakdown(
                    images = images,
                    videos = videos,
                    messages = messages,
                    cache = cache,
                    total = images + videos + messages + cache
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Clear cache
     */
    fun clearCache() {
        viewModelScope.launch {
            try {
                context.cacheDir.deleteRecursively()
                calculateStorageUsage()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Clear images cache
     */
    fun clearImages() {
        viewModelScope.launch {
            // TODO: Implement image cache clearing
            calculateStorageUsage()
        }
    }
    
    /**
     * Clear videos cache
     */
    fun clearVideos() {
        viewModelScope.launch {
            // TODO: Implement video cache clearing
            calculateStorageUsage()
        }
    }
    
    /**
     * Reset to defaults
     */
    fun resetToDefaults() {
        viewModelScope.launch {
            dataStoragePreferences.resetToDefaults()
        }
    }
}

/**
 * Factory for DataStorageViewModel
 */
class DataStorageViewModelFactory(
    private val context: Context
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DataStorageViewModel::class.java)) {
            return DataStorageViewModel(
                context = context,
                dataStoragePreferences = DataStoragePreferences(context)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
