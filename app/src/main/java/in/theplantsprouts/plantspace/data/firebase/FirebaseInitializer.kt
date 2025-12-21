package `in`.theplantsprouts.plantspace.data.firebase

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Firebase Initializer
 * Handles initialization of Firebase services including FCM
 */
object FirebaseInitializer {
    
    /**
     * Initialize Firebase services
     */
    fun initialize(context: Context) {
        // Initialize Firebase Config
        FirebaseConfig.initialize()
        
        // Initialize FCM token
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get and upload FCM token if user is authenticated
                if (FirebaseConfig.isUserAuthenticated) {
                    FCMTokenManager.uploadToken(context)
                    
                    // Subscribe to default topics
                    FCMTokenManager.subscribeToTopic("all_users")
                }
            } catch (e: Exception) {
                android.util.Log.e("FirebaseInitializer", "Failed to initialize FCM: ${e.message}")
            }
        }
    }
    
    /**
     * Initialize user-specific Firebase services after login
     */
    fun initializeUserServices(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = FirebaseConfig.currentUserId ?: return@launch
                
                // Upload FCM token
                FCMTokenManager.uploadToken(context)
                
                // Subscribe to user-specific topics
                FCMTokenManager.subscribeToTopic("user_$userId")
                FCMTokenManager.subscribeToTopic("all_users")
                
                android.util.Log.d("FirebaseInitializer", "User services initialized for: $userId")
            } catch (e: Exception) {
                android.util.Log.e("FirebaseInitializer", "Failed to initialize user services: ${e.message}")
            }
        }
    }
    
    /**
     * Cleanup Firebase services on logout
     */
    fun cleanup(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = FirebaseConfig.currentUserId
                
                // Unsubscribe from topics
                if (userId != null) {
                    FCMTokenManager.unsubscribeFromTopic("user_$userId")
                }
                FCMTokenManager.unsubscribeFromTopic("all_users")
                
                // Delete FCM token
                FCMTokenManager.deleteToken(context)
                
                android.util.Log.d("FirebaseInitializer", "Firebase services cleaned up")
            } catch (e: Exception) {
                android.util.Log.e("FirebaseInitializer", "Failed to cleanup Firebase services: ${e.message}")
            }
        }
    }
}
