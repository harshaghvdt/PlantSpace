package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.preferences.NotificationChannel
import `in`.theplantsprouts.plantspace.data.preferences.NotificationPreferences
import `in`.theplantsprouts.plantspace.data.preferences.NotificationSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for notification settings
 */
class NotificationPreferencesViewModel(
    private val notificationPreferences: NotificationPreferences
) : ViewModel() {
    
    val settings = notificationPreferences.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NotificationSettings()
        )
    
    /**
     * Toggle push notifications
     */
    fun togglePushNotifications(enabled: Boolean) {
        viewModelScope.launch {
            notificationPreferences.setPushEnabled(enabled)
        }
    }
    
    /**
     * Toggle specific notification channel
     */
    fun toggleChannel(channel: NotificationChannel, enabled: Boolean) {
        viewModelScope.launch {
            notificationPreferences.setChannelEnabled(channel, enabled)
        }
    }
    
    /**
     * Toggle sound
     */
    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            notificationPreferences.setSoundEnabled(enabled)
        }
    }
    
    /**
     * Toggle vibration
     */
    fun toggleVibration(enabled: Boolean) {
        viewModelScope.launch {
            notificationPreferences.setVibrationEnabled(enabled)
        }
    }
    
    /**
     * Toggle quiet mode
     */
    fun toggleQuietMode(enabled: Boolean) {
        viewModelScope.launch {
            notificationPreferences.setQuietModeEnabled(enabled)
        }
    }
    
    /**
     * Set quiet mode time range
     */
    fun setQuietModeTime(start: String, end: String) {
        viewModelScope.launch {
            notificationPreferences.setQuietModeTime(start, end)
        }
    }
    
    /**
     * Reset to defaults
     */
    fun resetToDefaults() {
        viewModelScope.launch {
            notificationPreferences.resetToDefaults()
        }
    }
}

/**
 * Factory for NotificationPreferencesViewModel
 */
class NotificationPreferencesViewModelFactory(
    private val context: Context
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotificationPreferencesViewModel::class.java)) {
            return NotificationPreferencesViewModel(
                notificationPreferences = NotificationPreferences(context)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
