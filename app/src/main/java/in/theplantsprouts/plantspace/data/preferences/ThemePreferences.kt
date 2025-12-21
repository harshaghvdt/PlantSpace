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
 * Dark mode preferences
 */
enum class DarkMode {
    LIGHT,
    DARK,
    SYSTEM; // Follow system setting
    
    companion object {
        fun fromString(value: String): DarkMode {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                SYSTEM // Default to system
            }
        }
    }
}

/**
 * DataStore for theme preferences
 */
private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

class ThemePreferences(private val context: Context) {
    
    companion object {
        private val DARK_MODE_KEY = stringPreferencesKey("dark_mode")
    }
    

    
    /**
     * Get dark mode preference
     */
    val darkMode: Flow<DarkMode> = context.themeDataStore.data
        .map { preferences ->
            DarkMode.fromString(preferences[DARK_MODE_KEY] ?: DarkMode.SYSTEM.name)
        }
    

    
    /**
     * Set dark mode
     */
    suspend fun setDarkMode(darkMode: DarkMode) {
        context.themeDataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = darkMode.name
        }
    }
    
    /**
     * Reset to defaults
     */
    suspend fun resetToDefaults() {
        context.themeDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
