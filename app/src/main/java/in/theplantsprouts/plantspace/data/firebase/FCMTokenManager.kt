package `in`.theplantsprouts.plantspace.data.firebase

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Firebase Cloud Messaging Token Manager
 * Handles FCM token registration and management
 */
object FCMTokenManager {
    
    private const val PREFS_NAME = "fcm_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"
    
    /**
     * Get current FCM token
     */
    suspend fun getToken(context: Context): String? = withContext(Dispatchers.IO) {
        try {
            // Try to get from SharedPreferences first
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedToken = prefs.getString(KEY_FCM_TOKEN, null)
            
            if (savedToken != null) {
                return@withContext savedToken
            }
            
            // If not in preferences, get from FirebaseMessaging
            val token = FirebaseMessaging.getInstance().token.await()
            
            // Save to preferences
            prefs.edit()
                .putString(KEY_FCM_TOKEN, token)
                .apply()
            
            token
        } catch (e: Exception) {
            android.util.Log.e("FCMTokenManager", "Failed to get token: ${e.message}")
            null
        }
    }
    
    /**
     * Subscribe to topic
     */
    suspend fun subscribeToTopic(topic: String): Boolean = withContext(Dispatchers.IO) {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            android.util.Log.d("FCMTokenManager", "Subscribed to topic: $topic")
            true
        } catch (e: Exception) {
            android.util.Log.e("FCMTokenManager", "Failed to subscribe to topic $topic: ${e.message}")
            false
        }
    }
    
    /**
     * Unsubscribe from topic
     */
    suspend fun unsubscribeFromTopic(topic: String): Boolean = withContext(Dispatchers.IO) {
        try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
            android.util.Log.d("FCMTokenManager", "Unsubscribed from topic: $topic")
            true
        } catch (e: Exception) {
            android.util.Log.e("FCMTokenManager", "Failed to unsubscribe from topic $topic: ${e.message}")
            false
        }
    }
    
    /**
     * Upload token to Firestore for user
     */
    suspend fun uploadToken(context: Context): Boolean = withContext(Dispatchers.IO) {
        try {
            val token = getToken(context) ?: return@withContext false
            val currentUserId = FirebaseConfig.currentUserId ?: return@withContext false
            
            FirebaseConfig.firestore
                .collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .update(
                    mapOf(
                        "fcmToken" to token,
                        "fcmTokenUpdatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                )
                .await()
            
            android.util.Log.d("FCMTokenManager", "Token uploaded to Firestore")
            true
        } catch (e: Exception) {
            android.util.Log.e("FCMTokenManager", "Failed to upload token: ${e.message}")
            false
        }
    }
    
    /**
     * Delete token (on logout)
     */
    suspend fun deleteToken(context: Context): Boolean = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
            
            // Delete from Firebase
            FirebaseMessaging.getInstance().deleteToken().await()
            
            // Remove from SharedPreferences
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_FCM_TOKEN)
                .apply()
            
            // Remove from Firestore if user is logged in
            if (currentUserId != null) {
                FirebaseConfig.firestore
                    .collection(FirestoreCollections.USERS)
                    .document(currentUserId)
                    .update("fcmToken", null)
                    .await()
            }
            
            android.util.Log.d("FCMTokenManager", "Token deleted")
            true
        } catch (e: Exception) {
            android.util.Log.e("FCMTokenManager", "Failed to delete token: ${e.message}")
            false
        }
    }
    
    /**
     * Check if notifications are enabled
     */
    fun areNotificationsEnabled(context: Context): Boolean {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) 
            as? android.app.NotificationManager
        
        return notificationManager?.areNotificationsEnabled() ?: false
    }
    
    /**
     * Request notification permission (for Android 13+)
     */
    fun shouldRequestNotificationPermission(context: Context): Boolean {
        return android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
               !areNotificationsEnabled(context)
    }
}
