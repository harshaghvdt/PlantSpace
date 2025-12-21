package `in`.theplantsprouts.plantspace.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.storage.FirebaseStorage

/**
 * Firebase Configuration and Access
 * Provides singleton access to Firebase services
 */
object FirebaseConfig {
    
    /**
     * Firebase Authentication instance
     */
    val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }
    
    /**
     * Current authenticated user
     */
    val currentUser: FirebaseUser?
        get() = auth.currentUser
    
    /**
     * Current user ID
     */
    val currentUserId: String?
        get() = currentUser?.uid
    
    /**
     * Check if user is authenticated
     */
    val isUserAuthenticated: Boolean
        get() = currentUser != null
    
    /**
     * Firestore Database instance
     */
    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance().apply {
            // Configure Firestore settings for better performance and real-time sync
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true) // Enable offline persistence
                .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                .build()
        }
    }
    
    /**
     * Initialize Firebase and ensure proper configuration
     */
    fun initialize() {
        // Force initialization of Firebase services
        auth
        firestore
        storage
    }
    
    /**
     * Cloud Storage instance
     */
    val storage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance()
    }
    
    /**
     * Storage reference for user profile images
     */
    fun getUserProfileStorageRef(userId: String) = 
        storage.reference.child("users/$userId/profile")
    
    /**
     * Storage reference for post images
     */
    fun getPostStorageRef(userId: String, postId: String) =
        storage.reference.child("posts/$userId/$postId")
    
    /**
     * Storage reference for message images
     */
    fun getMessageStorageRef(senderId: String, conversationId: String) =
        storage.reference.child("messages/$senderId/$conversationId")
    
    /**
     * Sign out current user
     */
    fun signOut() {
        auth.signOut()
    }
}



/**
 * Storage Paths
 */
object StoragePaths {
    const val USERS = "users"
    const val POSTS = "posts"
    const val MESSAGES = "messages"
    const val TEMP = "temp"
    const val STORIES = "stories"
    const val PLANTS = "plants"
    
    fun userProfile(userId: String) = "$USERS/$userId/profile"
    fun userCover(userId: String) = "$USERS/$userId/cover"
    fun postImages(userId: String, postId: String) = "$POSTS/$userId/$postId"
    fun messageImages(senderId: String, conversationId: String) = "$MESSAGES/$senderId/$conversationId"
    fun tempUpload(userId: String) = "$TEMP/$userId"
}
