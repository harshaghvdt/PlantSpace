package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.app.Application
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.preferences.DarkMode
import `in`.theplantsprouts.plantspace.data.preferences.ThemePreferences

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for managing theme preferences
 */
class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    
    private val themePreferences = ThemePreferences(application.applicationContext)
    

    
    // Dark mode state
    private val _darkMode = MutableStateFlow(DarkMode.SYSTEM)
    val darkMode: StateFlow<DarkMode> = _darkMode.asStateFlow()
    
    // Computed dark theme boolean
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()
    
    init {
        // Load saved preferences
        
        viewModelScope.launch {
            themePreferences.darkMode.collect { mode ->
                _darkMode.value = mode
            }
        }
    }
    

    
    /**
     * Set dark mode preference
     */
    fun setDarkMode(darkMode: DarkMode) {
        viewModelScope.launch {
            themePreferences.setDarkMode(darkMode)
            _darkMode.value = darkMode
        }
    }
    

    
    /**
     * Update dark theme state based on system theme
     * Call this from composable with system theme state
     */
    fun updateSystemTheme(isSystemDark: Boolean) {
        _isDarkTheme.value = when (_darkMode.value) {
            DarkMode.LIGHT -> false
            DarkMode.DARK -> true
            DarkMode.SYSTEM -> isSystemDark
        }
    }
    
    /**
     * Get the effective dark theme boolean for current settings
     */
    @Composable
    fun shouldUseDarkTheme(): Boolean {
        val systemDark = isSystemInDarkTheme()
        return when (_darkMode.value) {
            DarkMode.LIGHT -> false
            DarkMode.DARK -> true
            DarkMode.SYSTEM -> systemDark
        }
    }
    
    /**
     * Reset all theme preferences to defaults
     */
    fun resetToDefaults() {
        viewModelScope.launch {
            themePreferences.resetToDefaults()
            _darkMode.value = DarkMode.SYSTEM
        }
    }
}
