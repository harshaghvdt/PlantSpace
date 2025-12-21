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
 * Font size options
 */
enum class FontSize {
    SMALL,
    MEDIUM,
    LARGE,
    EXTRA_LARGE;
    
    companion object {
        fun fromString(value: String): FontSize {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                MEDIUM
            }
        }
    }
    
    val label: String
        get() = when (this) {
            SMALL -> "Small"
            MEDIUM -> "Medium"
            LARGE -> "Large"
            EXTRA_LARGE -> "Extra Large"
        }
    
    val scaleFactor: Float
        get() = when (this) {
            SMALL -> 0.85f
            MEDIUM -> 1.0f
            LARGE -> 1.15f
            EXTRA_LARGE -> 1.3f
        }
}

/**
 * Contrast mode options
 */
enum class ContrastMode {
    NORMAL,
    HIGH;
    
    companion object {
        fun fromString(value: String): ContrastMode {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                NORMAL
            }
        }
    }
    
    val label: String
        get() = when (this) {
            NORMAL -> "Normal"
            HIGH -> "High Contrast"
        }
}

/**
 * Accessibility settings data class
 */
data class AccessibilitySettings(
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val reduceAnimations: Boolean = false,
    val largerTouchTargets: Boolean = false,
    val fontSize: FontSize = FontSize.MEDIUM,
    val contrastMode: ContrastMode = ContrastMode.NORMAL,
    val screenReaderOptimized: Boolean = false
) {
    val fontSizeLabel: String = fontSize.label
    val contrastModeLabel: String = contrastMode.label
}

/**
 * DataStore for accessibility preferences
 */
private val Context.accessibilityDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "accessibility_preferences"
)

class AccessibilityPreferences(private val context: Context) {
    
    companion object {
        private val HAPTIC_ENABLED_KEY = booleanPreferencesKey("haptic_enabled")
        private val SOUND_ENABLED_KEY = booleanPreferencesKey("sound_enabled")
        private val REDUCE_ANIMATIONS_KEY = booleanPreferencesKey("reduce_animations")
        private val LARGER_TOUCH_TARGETS_KEY = booleanPreferencesKey("larger_touch_targets")
        private val FONT_SIZE_KEY = stringPreferencesKey("font_size")
        private val CONTRAST_MODE_KEY = stringPreferencesKey("contrast_mode")
        private val SCREEN_READER_KEY = booleanPreferencesKey("screen_reader_optimized")
    }
    
    /**
     * Get accessibility settings as Flow
     */
    val settings: Flow<AccessibilitySettings> = context.accessibilityDataStore.data
        .map { preferences ->
            AccessibilitySettings(
                hapticEnabled = preferences[HAPTIC_ENABLED_KEY] ?: true,
                soundEnabled = preferences[SOUND_ENABLED_KEY] ?: true,
                reduceAnimations = preferences[REDUCE_ANIMATIONS_KEY] ?: false,
                largerTouchTargets = preferences[LARGER_TOUCH_TARGETS_KEY] ?: false,
                fontSize = FontSize.fromString(
                    preferences[FONT_SIZE_KEY] ?: FontSize.MEDIUM.name
                ),
                contrastMode = ContrastMode.fromString(
                    preferences[CONTRAST_MODE_KEY] ?: ContrastMode.NORMAL.name
                ),
                screenReaderOptimized = preferences[SCREEN_READER_KEY] ?: false
            )
        }
    
    /**
     * Toggle haptic feedback
     */
    suspend fun setHapticEnabled(enabled: Boolean) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[HAPTIC_ENABLED_KEY] = enabled
        }
    }
    
    /**
     * Toggle sound effects
     */
    suspend fun setSoundEnabled(enabled: Boolean) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[SOUND_ENABLED_KEY] = enabled
        }
    }
    
    /**
     * Toggle reduce animations
     */
    suspend fun setReduceAnimations(reduce: Boolean) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[REDUCE_ANIMATIONS_KEY] = reduce
        }
    }
    
    /**
     * Toggle larger touch targets
     */
    suspend fun setLargerTouchTargets(larger: Boolean) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[LARGER_TOUCH_TARGETS_KEY] = larger
        }
    }
    
    /**
     * Set font size
     */
    suspend fun setFontSize(fontSize: FontSize) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[FONT_SIZE_KEY] = fontSize.name
        }
    }
    
    /**
     * Set contrast mode
     */
    suspend fun setContrastMode(mode: ContrastMode) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[CONTRAST_MODE_KEY] = mode.name
        }
    }
    
    /**
     * Toggle screen reader optimization
     */
    suspend fun setScreenReaderOptimized(optimized: Boolean) {
        context.accessibilityDataStore.edit { preferences ->
            preferences[SCREEN_READER_KEY] = optimized
        }
    }
    
    /**
     * Reset to defaults
     */
    suspend fun resetToDefaults() {
        context.accessibilityDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
