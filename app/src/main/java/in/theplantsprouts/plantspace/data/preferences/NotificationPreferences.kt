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
 * Notification channel types
 */
enum class NotificationChannel {
    LIKES,          // Waters 💧
    COMMENTS,       // Fertilizes 🌱
    FOLLOWS,        // New Followers 🪴
    MENTIONS,       // User mentions
    MESSAGES,       // Direct messages 💬
    SHARES,         // Propagates 🌿
    POST_UPDATES    // Post activity
}

/**
 * Notification settings data class
 */
data class NotificationSettings(
    val pushEnabled: Boolean = true,
    val channels: Map<NotificationChannel, Boolean> = mapOf(
        NotificationChannel.LIKES to true,
        NotificationChannel.COMMENTS to true,
        NotificationChannel.FOLLOWS to true,
        NotificationChannel.MENTIONS to true,
        NotificationChannel.MESSAGES to true,
        NotificationChannel.SHARES to true,
        NotificationChannel.POST_UPDATES to true
    ),
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val quietModeEnabled: Boolean = false,
    val quietModeStart: String = "22:00",
    val quietModeEnd: String = "07:00"
)

/**
 * DataStore for notification preferences
 */
private val Context.notificationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "notification_preferences"
)

class NotificationPreferences(private val context: Context) {
    
    companion object {
        private val PUSH_ENABLED_KEY = booleanPreferencesKey("push_enabled")
        private val SOUND_ENABLED_KEY = booleanPreferencesKey("sound_enabled")
        private val VIBRATION_ENABLED_KEY = booleanPreferencesKey("vibration_enabled")
        private val QUIET_MODE_ENABLED_KEY = booleanPreferencesKey("quiet_mode_enabled")
        private val QUIET_MODE_START_KEY = stringPreferencesKey("quiet_mode_start")
        private val QUIET_MODE_END_KEY = stringPreferencesKey("quiet_mode_end")
        
        // Individual channel keys
        private val LIKES_KEY = booleanPreferencesKey("notif_likes")
        private val COMMENTS_KEY = booleanPreferencesKey("notif_comments")
        private val FOLLOWS_KEY = booleanPreferencesKey("notif_follows")
        private val MENTIONS_KEY = booleanPreferencesKey("notif_mentions")
        private val MESSAGES_KEY = booleanPreferencesKey("notif_messages")
        private val SHARES_KEY = booleanPreferencesKey("notif_shares")
        private val POST_UPDATES_KEY = booleanPreferencesKey("notif_post_updates")
    }
    
    /**
     * Get notification settings as Flow
     */
    val settings: Flow<NotificationSettings> = context.notificationDataStore.data
        .map { preferences ->
            NotificationSettings(
                pushEnabled = preferences[PUSH_ENABLED_KEY] ?: true,
                channels = mapOf(
                    NotificationChannel.LIKES to (preferences[LIKES_KEY] ?: true),
                    NotificationChannel.COMMENTS to (preferences[COMMENTS_KEY] ?: true),
                    NotificationChannel.FOLLOWS to (preferences[FOLLOWS_KEY] ?: true),
                    NotificationChannel.MENTIONS to (preferences[MENTIONS_KEY] ?: true),
                    NotificationChannel.MESSAGES to (preferences[MESSAGES_KEY] ?: true),
                    NotificationChannel.SHARES to (preferences[SHARES_KEY] ?: true),
                    NotificationChannel.POST_UPDATES to (preferences[POST_UPDATES_KEY] ?: true)
                ),
                soundEnabled = preferences[SOUND_ENABLED_KEY] ?: true,
                vibrationEnabled = preferences[VIBRATION_ENABLED_KEY] ?: true,
                quietModeEnabled = preferences[QUIET_MODE_ENABLED_KEY] ?: false,
                quietModeStart = preferences[QUIET_MODE_START_KEY] ?: "22:00",
                quietModeEnd = preferences[QUIET_MODE_END_KEY] ?: "07:00"
            )
        }
    
    /**
     * Toggle push notifications
     */
    suspend fun setPushEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { preferences ->
            preferences[PUSH_ENABLED_KEY] = enabled
        }
    }
    
    /**
     * Toggle notification channel
     */
    suspend fun setChannelEnabled(channel: NotificationChannel, enabled: Boolean) {
        context.notificationDataStore.edit { preferences ->
            val key = when (channel) {
                NotificationChannel.LIKES -> LIKES_KEY
                NotificationChannel.COMMENTS -> COMMENTS_KEY
                NotificationChannel.FOLLOWS -> FOLLOWS_KEY
                NotificationChannel.MENTIONS -> MENTIONS_KEY
                NotificationChannel.MESSAGES -> MESSAGES_KEY
                NotificationChannel.SHARES -> SHARES_KEY
                NotificationChannel.POST_UPDATES -> POST_UPDATES_KEY
            }
            preferences[key] = enabled
        }
    }
    
    /**
     * Toggle sound
     */
    suspend fun setSoundEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { preferences ->
            preferences[SOUND_ENABLED_KEY] = enabled
        }
    }
    
    /**
     * Toggle vibration
     */
    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { preferences ->
            preferences[VIBRATION_ENABLED_KEY] = enabled
        }
    }
    
    /**
     * Toggle quiet mode
     */
    suspend fun setQuietModeEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { preferences ->
            preferences[QUIET_MODE_ENABLED_KEY] = enabled
        }
    }
    
    /**
     * Set quiet mode time range
     */
    suspend fun setQuietModeTime(start: String, end: String) {
        context.notificationDataStore.edit { preferences ->
            preferences[QUIET_MODE_START_KEY] = start
            preferences[QUIET_MODE_END_KEY] = end
        }
    }
    
    /**
     * Reset to defaults
     */
    suspend fun resetToDefaults() {
        context.notificationDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
