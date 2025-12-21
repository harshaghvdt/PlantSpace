package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.preferences.CommentPermission
import `in`.theplantsprouts.plantspace.data.preferences.MessagePermission
import `in`.theplantsprouts.plantspace.data.preferences.PrivacyPreferences
import `in`.theplantsprouts.plantspace.data.preferences.PrivacySettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for privacy settings
 */
class PrivacyViewModel(
    private val privacyPreferences: PrivacyPreferences
) : ViewModel() {
    
    val settings = privacyPreferences.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PrivacySettings()
        )
    
    /**
     * Toggle private account
     */
    fun togglePrivateAccount(isPrivate: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setPrivateAccount(isPrivate)
        }
    }
    
    /**
     * Toggle activity status
     */
    fun toggleActivityStatus(show: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setActivityStatus(show)
        }
    }
    
    /**
     * Set message permission
     */
    fun setMessagePermission(permission: MessagePermission) {
        viewModelScope.launch {
            privacyPreferences.setMessagePermission(permission)
        }
    }
    
    /**
     * Set comment permission
     */
    fun setCommentPermission(permission: CommentPermission) {
        viewModelScope.launch {
            privacyPreferences.setCommentPermission(permission)
        }
    }
    
    /**
     * Toggle mentions
     */
    fun toggleAllowMentions(allow: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setAllowMentions(allow)
        }
    }
    
    /**
     * Toggle read receipts
     */
    fun toggleReadReceipts(show: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setReadReceipts(show)
        }
    }
    
    /**
     * Toggle hide offensive comments
     */
    fun toggleHideOffensiveComments(hide: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setHideOffensiveComments(hide)
        }
    }
    
    /**
     * Toggle screenshots
     */
    fun toggleAllowScreenshots(allow: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setAllowScreenshots(allow)
        }
    }
    
    /**
     * Toggle followers list visibility
     */
    fun toggleShowFollowersList(show: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setShowFollowersList(show)
        }
    }
    
    /**
     * Toggle following list visibility
     */
    fun toggleShowFollowingList(show: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setShowFollowingList(show)
        }
    }
    
    /**
     * Toggle posts public visibility
     */
    fun toggleShowPostsToPublic(show: Boolean) {
        viewModelScope.launch {
            privacyPreferences.setShowPostsToPublic(show)
        }
    }
    
    /**
     * Reset to defaults
     */
    fun resetToDefaults() {
        viewModelScope.launch {
            privacyPreferences.resetToDefaults()
        }
    }
}

/**
 * Factory for PrivacyViewModel
 */
class PrivacyViewModelFactory(
    private val context: Context
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PrivacyViewModel::class.java)) {
            return PrivacyViewModel(
                privacyPreferences = PrivacyPreferences(context)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
