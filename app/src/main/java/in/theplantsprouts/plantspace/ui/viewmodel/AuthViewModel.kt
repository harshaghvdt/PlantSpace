package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.repository.AuthRepository
import `in`.theplantsprouts.plantspace.data.repository.UserRepository
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.data.repository.ChatRepository
import `in`.theplantsprouts.plantspace.data.encryption.EncryptionService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Authentication operations
 * Manages authentication state and user session
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = AuthRepository(application.applicationContext)
    private val userRepository = UserRepository()
    private val encryptionService = EncryptionService(application.applicationContext)
    private val chatRepository = ChatRepository(encryptionService)
    
    // Authentication state
    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    // Current user
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private var hasCheckedAuth = false
    private var profileListenerJob: Job? = null
    
    init {
        checkAuthStatus()
    }
    
    /**
     * Check if user is already authenticated
     * Only checks once per app lifecycle
     */
    private fun checkAuthStatus() {
        if (hasCheckedAuth) return
        hasCheckedAuth = true
        
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            if (repository.isAuthenticated()) {
                val result = repository.getCurrentUser()
                if (result is Result.Success && result.data != null) {
                    _currentUser.value = result.data
                    _authState.value = AuthState.Authenticated(result.data)
                    // Start listening to profile updates
                    startProfileListener(result.data.id)
                    // Ensure encryption keys are uploaded
                    uploadEncryptionKeys()
                } else {
                    // Token exists but user data is invalid, logout
                    repository.logout()
                    _authState.value = AuthState.Unauthenticated
                }
            } else {
                _authState.value = AuthState.Unauthenticated
            }
        }
    }
    
    /**
     * Start listening to current user profile updates
     */
    private fun startProfileListener(userId: String) {
        profileListenerJob?.cancel()
        profileListenerJob = viewModelScope.launch {
            userRepository.getUserProfileRealtime(userId).collect { result ->
                if (result is Result.Success) {
                    _currentUser.value = result.data
                    _authState.value = AuthState.Authenticated(result.data)
                }
            }
        }
    }
    
    /**
     * Stop listening to profile updates
     */
    private fun stopProfileListener() {
        profileListenerJob?.cancel()
        profileListenerJob = null
    }
    
    /**
     * Sign up new user
     */
    fun signUp(
        email: String,
        password: String,
        fullName: String,
        username: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = AuthState.Loading
            
            val result = repository.signUp(email, password, fullName, username)
            
            _isLoading.value = false
            
            when (result) {
                is Result.Success -> {
                    _currentUser.value = result.data
                    // Start listening to profile updates
                    startProfileListener(result.data.id)
                    // Ensure encryption keys are uploaded
                    uploadEncryptionKeys()
                    // Check if profile setup is complete
                    if (result.data.isProfileComplete) {
                        _authState.value = AuthState.Authenticated(result.data)
                    } else {
                        _authState.value = AuthState.NeedsProfileSetup(result.data)
                    }
                }
                is Result.Error -> {
                    _authState.value = AuthState.Error(result.exception.message ?: "Sign up failed")
                }
                Result.Loading -> {
                    // Already handled
                }
            }
        }
    }
    
    /**
     * Login existing user
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authState.value = AuthState.Loading
            
            val result = repository.login(email, password)
            
            _isLoading.value = false
            
            when (result) {
                is Result.Success -> {
                    _currentUser.value = result.data
                    _authState.value = AuthState.Authenticated(result.data)
                    // Start listening to profile updates
                    startProfileListener(result.data.id)
                    // Ensure encryption keys are uploaded
                    uploadEncryptionKeys()
                }
                is Result.Error -> {
                    _authState.value = AuthState.Error(result.exception.message ?: "Login failed")
                }
                Result.Loading -> {
                    // Already handled
                }
            }
        }
    }
    
    /**
     * Logout current user
     */
    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            
            // Stop profile listener
            stopProfileListener()
            
            val result = repository.logout()
            
            _isLoading.value = false
            
            when (result) {
                is Result.Success -> {
                    _currentUser.value = null
                    _authState.value = AuthState.Unauthenticated
                }
                is Result.Error -> {
                    _authState.value = AuthState.Error("Logout failed")
                }
                Result.Loading -> {
                    // Already handled
                }
            }
        }
    }
    
    /**
     * Send password reset email
     */
    fun sendPasswordResetEmail(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            
            val result = repository.sendPasswordResetEmail(email)
            
            _isLoading.value = false
            
            when (result) {
                is Result.Success -> {
                    onResult(true, "Password reset email sent successfully")
                }
                is Result.Error -> {
                    onResult(false, result.exception.message ?: "Failed to send reset email")
                }
                Result.Loading -> {
                    // Already handled
                }
            }
        }
    }
    
    /**
     * Reset auth state (clear errors)
     */
    fun resetAuthState() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Initial
        }
    }
    
    /**
     * Get auth token for API calls
     */
    fun getAuthToken(): String? {
        return repository.getAuthToken()
    }
    
    /**
     * Send email verification to current user
     */
    fun sendEmailVerification(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            
            val result = repository.sendEmailVerification()
            
            _isLoading.value = false
            
            when (result) {
                is Result.Success -> {
                    onResult(true, "Verification email sent successfully")
                }
                is Result.Error -> {
                    onResult(false, result.exception.message ?: "Failed to send verification email")
                }
                Result.Loading -> {
                    // Already handled
                }
            }
        }
    }
    
    /**
     * Check if email is verified
     */
    fun checkEmailVerified(): Boolean {
        viewModelScope.launch {
            repository.reloadUser()
        }
        return repository.isEmailVerified()
    }
    
    /**
     * Upload encryption keys if missing
     */
    private fun uploadEncryptionKeys() {
        viewModelScope.launch {
            try {
                chatRepository.checkAndUploadKeys()
                android.util.Log.d("AuthViewModel", "Encryption keys verified/uploaded")
            } catch (e: Exception) {
                android.util.Log.e("AuthViewModel", "Failed to upload encryption keys: ${e.message}")
            }
        }
    }
}

/**
 * Sealed class representing authentication states
 */
sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val user: User) : AuthState()
    data class NeedsProfileSetup(val user: User) : AuthState() // New user needs profile setup
    data class Error(val message: String) : AuthState()
}
