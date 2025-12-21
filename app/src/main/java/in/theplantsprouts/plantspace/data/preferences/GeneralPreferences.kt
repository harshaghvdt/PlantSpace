package `in`.theplantsprouts.plantspace.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Auto-play video options
 */
enum class AutoPlayMode {
    ALWAYS,
    WIFI_ONLY,
    NEVER;
    
    companion object {
        fun fromString(value: String): AutoPlayMode {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                WIFI_ONLY
            }
        }
    }
    
    val label: String
        get() = when (this) {
            ALWAYS -> "Always"
            WIFI_ONLY -> "WiFi Only"
            NEVER -> "Never"
        }
}

/**
 * General settings data class
 */
data class GeneralSettings(
    val language: String = "en",
    val languageLabel: String = "English (US)",
    val country: String = "US",
    val countryLabel: String = "United States",
    val autoPlayMode: AutoPlayMode = AutoPlayMode.WIFI_ONLY
) {
    val autoPlayLabel: String = autoPlayMode.label
}

/**
 * DataStore for general preferences
 */
private val Context.generalDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "general_preferences"
)

class GeneralPreferences(private val context: Context) {
    
    companion object {
        private val LANGUAGE_KEY = stringPreferencesKey("language")
        private val LANGUAGE_LABEL_KEY = stringPreferencesKey("language_label")
        private val COUNTRY_KEY = stringPreferencesKey("country")
        private val COUNTRY_LABEL_KEY = stringPreferencesKey("country_label")
        private val AUTO_PLAY_KEY = stringPreferencesKey("auto_play_mode")
    }
    
    /**
     * Get general settings as Flow
     */
    val settings: Flow<GeneralSettings> = context.generalDataStore.data
        .map { preferences ->
            GeneralSettings(
                language = preferences[LANGUAGE_KEY] ?: "en",
                languageLabel = preferences[LANGUAGE_LABEL_KEY] ?: "English (US)",
                country = preferences[COUNTRY_KEY] ?: "US",
                countryLabel = preferences[COUNTRY_LABEL_KEY] ?: "United States",
                autoPlayMode = AutoPlayMode.fromString(
                    preferences[AUTO_PLAY_KEY] ?: AutoPlayMode.WIFI_ONLY.name
                )
            )
        }
    
    /**
     * Set language
     */
    suspend fun setLanguage(code: String, label: String) {
        context.generalDataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = code
            preferences[LANGUAGE_LABEL_KEY] = label
        }
    }
    
    /**
     * Set country
     */
    suspend fun setCountry(code: String, label: String) {
        context.generalDataStore.edit { preferences ->
            preferences[COUNTRY_KEY] = code
            preferences[COUNTRY_LABEL_KEY] = label
        }
    }
    
    /**
     * Set auto-play mode
     */
    suspend fun setAutoPlayMode(mode: AutoPlayMode) {
        context.generalDataStore.edit { preferences ->
            preferences[AUTO_PLAY_KEY] = mode.name
        }
    }
    
    /**
     * Reset to defaults
     */
    suspend fun resetToDefaults() {
        context.generalDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
