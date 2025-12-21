package `in`.theplantsprouts.plantspace.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.repository.ImageRepository
import `in`.theplantsprouts.plantspace.data.repository.UserRepository
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for User operations including follow/unfollow
 */
class UserViewModel : ViewModel() {
    
    private val repository = UserRepository()
    
    // User profile state
    private val _userProfile = MutableStateFlow<Result<User>>(Result.Loading)
    val userProfile: StateFlow<Result<User>> = _userProfile.asStateFlow()
    
    // Follow/unfollow state
    private val _followState = MutableStateFlow<Result<Unit>>(Result.Loading)
    val followState: StateFlow<Result<Unit>> = _followState.asStateFlow()
    
    // Is following state
    private val _isFollowing = MutableStateFlow(false)
    val isFollowing: StateFlow<Boolean> = _isFollowing.asStateFlow()
    
    // Profile update state
    private val _updateState = MutableStateFlow<Result<Unit>>(Result.Loading)
    val updateState: StateFlow<Result<Unit>> = _updateState.asStateFlow()
    
    /**
     * Load user profile with real-time updates
     */
    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            _userProfile.value = Result.Loading
            
            // Subscribe to real-time updates
            repository.getUserProfileRealtime(userId).collect { result ->
                _userProfile.value = result
            }
        }
        
        // Check if current user is following this user
        checkFollowStatus(userId)
    }
    
    /**
     * Check if current user is following target user
     */
    private fun checkFollowStatus(userId: String) {
        viewModelScope.launch {
            val result = repository.isFollowing(userId)
            if (result is Result.Success) {
                _isFollowing.value = result.data
            }
        }
    }
    
    /**
     * Follow a user
     */
    /**
     * Follow a user
     */
    fun followUser(userId: String) {
        viewModelScope.launch {
            _followState.value = Result.Loading
            _followState.value = repository.followUser(userId)
            
            if (_followState.value is Result.Success) {
                _isFollowing.value = true
                
                // Update suggested users list locally to reflect change
                if (_suggestedUsers.value is Result.Success) {
                    val currentList = (_suggestedUsers.value as Result.Success<List<User>>).data
                    val updatedList = currentList.map { user ->
                        if (user.id == userId) {
                            user.copy(isFollowing = true)
                        } else {
                            user
                        }
                    }
                    _suggestedUsers.value = Result.Success(updatedList)
                }
            }
        }
    }
    
    /**
     * Unfollow a user
     */
    fun unfollowUser(userId: String) {
        viewModelScope.launch {
            _followState.value = Result.Loading
            _followState.value = repository.unfollowUser(userId)
            
            if (_followState.value is Result.Success) {
                _isFollowing.value = false
                
                // Update suggested users list locally to reflect change
                if (_suggestedUsers.value is Result.Success) {
                    val currentList = (_suggestedUsers.value as Result.Success<List<User>>).data
                    val updatedList = currentList.map { user ->
                        if (user.id == userId) {
                            user.copy(isFollowing = false)
                        } else {
                            user
                        }
                    }
                    _suggestedUsers.value = Result.Success(updatedList)
                }
            }
        }
    }
    
    /**
     * Toggle follow status
     */
    fun toggleFollow(userId: String) {
        if (_isFollowing.value) {
            unfollowUser(userId)
        } else {
            followUser(userId)
        }
    }
    
    /**
     * Update user profile for profile setup
     */
    private val imageRepository = ImageRepository()

    /**
     * Update user profile for profile setup
     */
    fun updateProfile(
        userId: String,
        fullName: String? = null,
        username: String? = null,
        bio: String? = null,
        location: String? = null,
        city: String? = null,
        state: String? = null,
        country: String? = null,
        website: String? = null,
        plantsGrown: List<String>? = null,
        plantsLiked: List<String>? = null,
        interests: List<String>? = null,
        profileImageUrl: String? = null,
        coverImageUrl: String? = null,
        phoneNumber: String? = null,
        experienceLevel: String? = null,
        purpose: List<String>? = null,
        plantZoneBadge: String? = null,
        gardenType: String? = null,
        gardeningStyle: String? = null,
        socialLinks: Map<String, String>? = null,
        birthday: Long? = null,
        gender: String? = null,
        privacySettings: Map<String, Boolean>? = null,
        markProfileComplete: Boolean = false
    ) {
        viewModelScope.launch {
            _updateState.value = Result.Loading
            
            var finalProfileImageUrl = profileImageUrl
            
            // Check if profileImageUrl is a local URI (starts with content://)
            if (profileImageUrl != null && profileImageUrl.startsWith("content://")) {
                val uri = android.net.Uri.parse(profileImageUrl)
                val path = imageRepository.generateProfileImagePath(userId)
                val uploadResult = imageRepository.uploadImage(uri, path)
                
                if (uploadResult is Result.Success) {
                    finalProfileImageUrl = uploadResult.data
                } else if (uploadResult is Result.Error) {
                    _updateState.value = Result.Error(uploadResult.exception)
                    return@launch
                }
            }
            
            _updateState.value = repository.updateUserProfile(
                userId = userId,
                fullName = fullName,
                username = username,
                bio = bio,
                location = location,
                city = city,
                state = state,
                country = country,
                website = website,
                plantsGrown = plantsGrown,
                plantsLiked = plantsLiked,
                interests = interests,
                profileImageUrl = finalProfileImageUrl,
                coverImageUrl = coverImageUrl,
                phoneNumber = phoneNumber,
                experienceLevel = experienceLevel,
                purpose = purpose,
                plantZoneBadge = plantZoneBadge,
                gardenType = gardenType,
                gardeningStyle = gardeningStyle,
                socialLinks = socialLinks,
                birthday = birthday,
                gender = gender,
                privacySettings = privacySettings,
                markProfileComplete = markProfileComplete
            )
        }
    }
    
    // Suggested users state
    private val _suggestedUsers = MutableStateFlow<Result<List<User>>>(Result.Loading)
    val suggestedUsers: StateFlow<Result<List<User>>> = _suggestedUsers.asStateFlow()

    /**
     * Load suggested users
     */
    /**
     * Load suggested users
     */
    fun loadSuggestedUsers() {
        viewModelScope.launch {
            _suggestedUsers.value = Result.Loading
            _suggestedUsers.value = repository.getSuggestedUsers()
        }
    }

    /**
     * Get followers
     */
    fun getFollowers(userId: String) = repository.getFollowers(userId)

    /**
     * Get following
     */
    fun getFollowing(userId: String) = repository.getFollowing(userId)

    /**
     * Reset update state
     */
    fun resetUpdateState() {
        _updateState.value = Result.Loading
    }
}
