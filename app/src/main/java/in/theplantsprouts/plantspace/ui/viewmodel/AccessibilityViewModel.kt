package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.preferences.AccessibilityPreferences
import `in`.theplantsprouts.plantspace.data.preferences.AccessibilitySettings
import `in`.theplantsprouts.plantspace.data.preferences.ContrastMode
import `in`.theplantsprouts.plantspace.data.preferences.FontSize
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for accessibility settings
 */
class AccessibilityViewModel(
    private val accessibilityPreferences: AccessibilityPreferences
) : ViewModel() {
    
    val settings = accessibilityPreferences.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AccessibilitySettings()
        )
    
    /**
     * Toggle haptic feedback
     */
    fun toggleHaptic(enabled: Boolean) {
        viewModelScope.launch {
            accessibilityPreferences.setHapticEnabled(enabled)
        }
    }
    
    /**
     * Toggle sound effects
     */
    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            accessibilityPreferences.setSoundEnabled(enabled)
        }
    }
    
    /**
     * Toggle reduce animations
     */
    fun toggleReduceAnimations(reduce: Boolean) {
        viewModelScope.launch {
            accessibilityPreferences.setReduceAnimations(reduce)
        }
    }
    
    /**
     * Toggle larger touch targets
     */
    fun toggleLargerTouchTargets(larger: Boolean) {
        viewModelScope.launch {
            accessibilityPreferences.setLargerTouchTargets(larger)
        }
    }
    
    /**
     * Set font size
     */
    fun setFontSize(fontSize: FontSize) {
        viewModelScope.launch {
            accessibilityPreferences.setFontSize(fontSize)
        }
    }
    
    /**
     * Set contrast mode
     */
    fun setContrastMode(mode: ContrastMode) {
        viewModelScope.launch {
            accessibilityPreferences.setContrastMode(mode)
        }
    }
    
    /**
     * Toggle screen reader optimization
     */
    fun toggleScreenReaderOptimized(optimized: Boolean) {
        viewModelScope.launch {
            accessibilityPreferences.setScreenReaderOptimized(optimized)
        }
    }
    
    /**
     * Reset to defaults
     */
    fun resetToDefaults() {
        viewModelScope.launch {
            accessibilityPreferences.resetToDefaults()
        }
    }
}

/**
 * Factory for AccessibilityViewModel
 */
class AccessibilityViewModelFactory(
    private val context: Context
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AccessibilityViewModel::class.java)) {
            return AccessibilityViewModel(
                accessibilityPreferences = AccessibilityPreferences(context)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
