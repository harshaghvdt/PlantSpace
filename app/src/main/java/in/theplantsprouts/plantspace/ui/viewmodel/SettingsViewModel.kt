package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.preferences.*
import `in`.theplantsprouts.plantspace.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

/**
 * Aggregate settings state
 */
data class SettingsState(
    val notification: NotificationSettings = NotificationSettings(),
    val privacy: PrivacySettings = PrivacySettings(),
    val accessibility: AccessibilitySettings = AccessibilitySettings(),
    val general: GeneralSettings = GeneralSettings(),
    val storage: DataStorageSettings = DataStorageSettings(),
    val blockedUsersCount: Int = 0,
    val is2FAEnabled: Boolean = false,
    val isVerified: Boolean = false,
    val messageRequestsCount: Int = 0,
    val archivedChatsCount: Int = 0,
    val cacheSize: Long = 0
)

/**
 * Main Settings ViewModel
 * Aggregates all settings and provides common functionality
 */
class SettingsViewModel(
    private val context: Context,
    private val userRepository: UserRepository,
    private val notificationPreferences: NotificationPreferences,
    private val privacyPreferences: PrivacyPreferences,
    private val accessibilityPreferences: AccessibilityPreferences,
    private val generalPreferences: GeneralPreferences,
    private val dataStoragePreferences: DataStoragePreferences,
    private val themePreferences: ThemePreferences
) : ViewModel() {
    
    // Aggregate all settings
    val settingsState = combine(
        notificationPreferences.settings,
        privacyPreferences.settings,
        accessibilityPreferences.settings,
        generalPreferences.settings,
        dataStoragePreferences.settings
    ) { notification, privacy, accessibility, general, storage ->
        SettingsState(
            notification = notification,
            privacy = privacy,
            accessibility = accessibility,
            general = general,
            storage = storage,
            blockedUsersCount = getBlockedUsersCount(),
            is2FAEnabled = is2FAEnabled(),
            isVerified = isVerified(),
            messageRequestsCount = getMessageRequestsCount(),
            archivedChatsCount = getArchivedChatsCount(),
            cacheSize = calculateCacheSize()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsState()
    )
    
    // Individual preference flows (for specific screens)
    val notificationSettings = notificationPreferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationSettings())
    
    val privacySettings = privacyPreferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrivacySettings())
    
    val accessibilitySettings = accessibilityPreferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccessibilitySettings())
    
    val generalSettings = generalPreferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GeneralSettings())
    
    val storageSettings = dataStoragePreferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DataStorageSettings())
    
    // User-specific data (placeholder implementations)
    private fun getBlockedUsersCount(): Int {
        // TODO: Get from UserRepository
        return 0
    }
    
    private fun is2FAEnabled(): Boolean {
        // TODO: Get from UserRepository or Firebase Auth
        return false
    }
    
    private fun isVerified(): Boolean {
        // TODO: Get from UserRepository
        return false
    }
    
    private fun getMessageRequestsCount(): Int {
        // TODO: Get from MessageRepository
        return 0
    }
    
    private fun getArchivedChatsCount(): Int {
        // TODO: Get from ChatRepository
        return 0
    }
    
    /**
     * Calculate cache size in MB
     */
    private fun calculateCacheSize(): Long {
        return try {
            val cacheDir = context.cacheDir
            val size = cacheDir.walkTopDown()
                .filter { it.isFile }
                .map { it.length() }
                .sum()
            size / (1024 * 1024) // Convert to MB
        } catch (e: Exception) {
            0L
        }
    }
    
    /**
     * Clear app cache
     */
    fun clearCache() {
        viewModelScope.launch {
            try {
                context.cacheDir.deleteRecursively()
                // Trigger state update
                settingsState.value
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Request data export
     */
    fun requestDataExport() {
        viewModelScope.launch {
            // TODO: Implement data export to JSON/ZIP
            // This would typically call a repository method that:
            // 1. Collects user data from Firestore
            // 2. Downloads images/media
            // 3. Creates a ZIP file
            // 4. Sends download link via email
        }
    }
    
    /**
     * Logout user
     */
    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                // Clear all preferences
                notificationPreferences.resetToDefaults()
                privacyPreferences.resetToDefaults()
                accessibilityPreferences.resetToDefaults()
                generalPreferences.resetToDefaults()
                dataStoragePreferences.resetToDefaults()
                themePreferences.resetToDefaults()
                
                // TODO: Sign out from Firebase
                // TODO: Clear user data
                
                onLogoutComplete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Reset all settings to defaults
     */
    fun resetAllSettings() {
        viewModelScope.launch {
            notificationPreferences.resetToDefaults()
            privacyPreferences.resetToDefaults()
            accessibilityPreferences.resetToDefaults()
            generalPreferences.resetToDefaults()
            dataStoragePreferences.resetToDefaults()
        }
    }
}

/**
 * Factory for SettingsViewModel with dependencies
 */
class SettingsViewModelFactory(
    private val context: Context,
    private val userRepository: UserRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(
                context = context,
                userRepository = userRepository,
                notificationPreferences = NotificationPreferences(context),
                privacyPreferences = PrivacyPreferences(context),
                accessibilityPreferences = AccessibilityPreferences(context),
                generalPreferences = GeneralPreferences(context),
                dataStoragePreferences = DataStoragePreferences(context),
                themePreferences = ThemePreferences(context)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
