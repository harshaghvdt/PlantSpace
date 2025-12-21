package `in`.theplantsprouts.plantspace.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.UserProfileChangeRequest
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.firebase.FirestoreCollections
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository for Authentication operations with Firebase Auth
 * Implements secure authentication with encrypted token storage
 */
class AuthRepository(context: Context) {
    
    private val firebaseAuth = FirebaseConfig.auth
    private val firestore = FirebaseConfig.firestore
    
    // Encrypted SharedPreferences for storing sensitive auth data
    private val encryptedPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        
        EncryptedSharedPreferences.create(
            context,
            "auth_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    /**
     * Sign up with email and password
     * Creates Firebase Auth account and Firestore user profile
     */
    suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        username: String
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            // Check if username is already taken
            val usernameExists = checkUsernameExists(username)
            if (usernameExists) {
                return@withContext Result.Error(Exception("Username is already taken"))
            }
            
            // Create Firebase Auth account
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user 
                ?: return@withContext Result.Error(Exception("Failed to create account"))
            
            // Update Firebase Auth profile
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(fullName)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()
            
            // Create user profile in Firestore
            val userId = firebaseUser.uid
            val userProfile = hashMapOf(
                "id" to userId,
                "fullName" to fullName,
                "username" to username.lowercase(),
                "email" to email,
                "bio" to "",
                "location" to "",
                "website" to "",
                "profileImageUrl" to "",
                "coverImageUrl" to "",
                "plantsGrown" to emptyList<String>(),
                "plantsLiked" to emptyList<String>(),
                "interests" to emptyList<String>(),
                "followersCount" to 0,
                "followingCount" to 0,
                "postsCount" to 0,
                "isVerified" to false,
                "isProfileComplete" to false,
                "createdAt" to System.currentTimeMillis(),
                "lastActive" to System.currentTimeMillis()
            )
            
            firestore.collection(FirestoreCollections.USERS)
                .document(userId)
                .set(userProfile)
                .await()
            
            // Store auth token securely
            firebaseUser.getIdToken(true).await()?.token?.let { token ->
                storeAuthToken(token)
            }
            
            // Return user object
            val user = User(
                id = userId,
                fullName = fullName,
                username = username,
                email = email,
                bio = "",
                location = "",
                profileImageUrl = "",
                coverImageUrl = "",
                followersCount = 0,
                followingCount = 0,
                postsCount = 0,
                isVerified = false,
                isProfileComplete = false
            )
            
            Result.Success(user)
        } catch (e: FirebaseAuthException) {
            Result.Error(Exception(getAuthErrorMessage(e.errorCode)))
        } catch (e: Exception) {
            Result.Error(Exception("Sign up failed: ${e.message}"))
        }
    }
    
    /**
     * Login with email and password
     */
    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            // Authenticate with Firebase
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
                ?: return@withContext Result.Error(Exception("Login failed"))
            
            // Get auth token and store securely
            firebaseUser.getIdToken(true).await()?.token?.let { token ->
                storeAuthToken(token)
            }
            
            // Fetch user profile from Firestore
            val userDoc = firestore.collection(FirestoreCollections.USERS)
                .document(firebaseUser.uid)
                .get()
                .await()
            
            if (!userDoc.exists()) {
                return@withContext Result.Error(Exception("User profile not found"))
            }
            
            val data = userDoc.data!!
            val user = User(
                id = firebaseUser.uid,
                fullName = data["fullName"] as? String ?: "",
                username = data["username"] as? String ?: "",
                email = data["email"] as? String ?: "",
                bio = data["bio"] as? String ?: "",
                location = data["location"] as? String ?: "",
                website = data["website"] as? String ?: "",
                profileImageUrl = data["profileImageUrl"] as? String ?: "",
                coverImageUrl = data["coverImageUrl"] as? String ?: "",
                plantsGrown = (data["plantsGrown"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                plantsLiked = (data["plantsLiked"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                interests = (data["interests"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                joinDate = data["createdAt"] as? Long ?: System.currentTimeMillis(),
                followersCount = (data["followersCount"] as? Long)?.toInt() ?: 0,
                followingCount = (data["followingCount"] as? Long)?.toInt() ?: 0,
                postsCount = (data["postsCount"] as? Long)?.toInt() ?: 0,
                isVerified = data["isVerified"] as? Boolean ?: false,
                isProfileComplete = data["isProfileComplete"] as? Boolean ?: false
            )
            
            // Update last active timestamp
            firestore.collection(FirestoreCollections.USERS)
                .document(firebaseUser.uid)
                .update("lastActive", System.currentTimeMillis())
                .await()
            
            Result.Success(user)
        } catch (e: FirebaseAuthException) {
            Result.Error(Exception(getAuthErrorMessage(e.errorCode)))
        } catch (e: Exception) {
            Result.Error(Exception("Login failed: ${e.message}"))
        }
    }
    
    /**
     * Logout and clear secure storage
     */
    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            firebaseAuth.signOut()
            clearAuthToken()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Send password reset email
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (e: FirebaseAuthException) {
            Result.Error(Exception(getAuthErrorMessage(e.errorCode)))
        } catch (e: Exception) {
            Result.Error(Exception("Failed to send reset email: ${e.message}"))
        }
    }
    
    /**
     * Get current authenticated user
     */
    suspend fun getCurrentUser(): Result<User?> = withContext(Dispatchers.IO) {
        try {
            val firebaseUser = firebaseAuth.currentUser
                ?: return@withContext Result.Success(null)
            
            val userDoc = firestore.collection(FirestoreCollections.USERS)
                .document(firebaseUser.uid)
                .get()
                .await()
            
            if (!userDoc.exists()) {
                return@withContext Result.Success(null)
            }
            
            val data = userDoc.data!!
            val user = User(
                id = firebaseUser.uid,
                fullName = data["fullName"] as? String ?: "",
                username = data["username"] as? String ?: "",
                email = data["email"] as? String ?: "",
                bio = data["bio"] as? String ?: "",
                location = data["location"] as? String ?: "",
                website = data["website"] as? String ?: "",
                profileImageUrl = data["profileImageUrl"] as? String ?: "",
                coverImageUrl = data["coverImageUrl"] as? String ?: "",
                plantsGrown = (data["plantsGrown"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                plantsLiked = (data["plantsLiked"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                interests = (data["interests"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                joinDate = data["createdAt"] as? Long ?: System.currentTimeMillis(),
                followersCount = (data["followersCount"] as? Long)?.toInt() ?: 0,
                followingCount = (data["followingCount"] as? Long)?.toInt() ?: 0,
                postsCount = (data["postsCount"] as? Long)?.toInt() ?: 0,
                isVerified = data["isVerified"] as? Boolean ?: false,
                isProfileComplete = data["isProfileComplete"] as? Boolean ?: false
            )
            
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Check if username already exists
     */
    private suspend fun checkUsernameExists(username: String): Boolean {
        return try {
            val query = firestore.collection(FirestoreCollections.USERS)
                .whereEqualTo("username", username.lowercase())
                .limit(1)
                .get()
                .await()
            
            !query.isEmpty
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Store auth token securely in encrypted preferences
     */
    private fun storeAuthToken(token: String) {
        encryptedPrefs.edit().apply {
            putString("auth_token", token)
            putLong("token_timestamp", System.currentTimeMillis())
            apply()
        }
    }
    
    /**
     * Get stored auth token
     */
    fun getAuthToken(): String? {
        return encryptedPrefs.getString("auth_token", null)
    }
    
    /**
     * Clear auth token from secure storage
     */
    private fun clearAuthToken() {
        encryptedPrefs.edit().clear().apply()
    }
    
    /**
     * Check if user is authenticated
     */
    fun isAuthenticated(): Boolean {
        return firebaseAuth.currentUser != null && getAuthToken() != null
    }
    
    /**
     * Send email verification to current user
     */
    suspend fun sendEmailVerification(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val user = firebaseAuth.currentUser
                ?: return@withContext Result.Error(Exception("No user logged in"))
            
            user.sendEmailVerification().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to send verification email: ${e.message}"))
        }
    }
    
    /**
     * Check if current user's email is verified
     */
    fun isEmailVerified(): Boolean {
        firebaseAuth.currentUser?.reload()
        return firebaseAuth.currentUser?.isEmailVerified ?: false
    }
    
    /**
     * Reload current user to refresh email verification status
     */
    suspend fun reloadUser(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            firebaseAuth.currentUser?.reload()?.await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get user-friendly error messages for Firebase Auth errors
     */
    private fun getAuthErrorMessage(errorCode: String): String {
        return when (errorCode) {
            "ERROR_INVALID_EMAIL" -> "Invalid email address format"
            "ERROR_USER_DISABLED" -> "This account has been disabled"
            "ERROR_USER_NOT_FOUND" -> "No account found with this email"
            "ERROR_WRONG_PASSWORD" -> "Incorrect password"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "An account with this email already exists"
            "ERROR_WEAK_PASSWORD" -> "Password is too weak"
            "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please try again later"
            "ERROR_NETWORK_REQUEST_FAILED" -> "Network error. Check your internet connection"
            else -> "Authentication failed. Please try again"
        }
    }
}
