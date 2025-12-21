package `in`.theplantsprouts.plantspace.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.firebase.FirestoreCollections
import `in`.theplantsprouts.plantspace.data.model.Notification
import `in`.theplantsprouts.plantspace.data.model.NotificationType
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository for Notification operations
 */
class NotificationRepository(
    private val userRepository: UserRepository = UserRepository()
) {
    
    private val firestore = FirebaseConfig.firestore
    private val notificationsCollection = firestore.collection(FirestoreCollections.NOTIFICATIONS)
    
    private val userCache = mutableMapOf<String, User>()
    
    /**
     * Get notifications for current user (real-time)
     */
    fun getNotifications(): Flow<Result<List<Notification>>> = callbackFlow {
        val currentUserId = FirebaseConfig.currentUserId
        if (currentUserId == null) {
            trySend(Result.Error(Exception("User not authenticated")))
            close()
            return@callbackFlow
        }
        
        val listener = notificationsCollection
            .whereEqualTo("recipientId", currentUserId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val notifications = snapshot.documents.mapNotNull { doc ->
                            try {
                                documentToNotification(doc.data ?: emptyMap())
                            } catch (e: Exception) {
                                android.util.Log.e("NotificationRepository", "Error parsing notification: ${e.message}")
                                null
                            }
                        }
                        trySend(Result.Success(notifications))
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Get unread notification count
     */
    suspend fun getUnreadCount(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val snapshot = notificationsCollection
                .whereEqualTo("recipientId", currentUserId)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            
            Result.Success(snapshot.size())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Mark notification as read
     */
    suspend fun markAsRead(notificationId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            notificationsCollection.document(notificationId)
                .update("isRead", true)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Mark all notifications as read
     */
    suspend fun markAllAsRead(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val snapshot = notificationsCollection
                .whereEqualTo("recipientId", currentUserId)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            
            snapshot.documents.forEach { doc ->
                doc.reference.update("isRead", true).await()
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Create a notification
     */
    suspend fun createNotification(
        recipientId: String,
        type: NotificationType,
        senderId: String,
        content: String,
        postId: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val notificationId = notificationsCollection.document().id
            
            val notificationData = hashMapOf(
                "id" to notificationId,
                "recipientId" to recipientId,
                "senderId" to senderId,
                "type" to type.name,
                "content" to content,
                "postId" to (postId ?: ""),
                "timestamp" to FieldValue.serverTimestamp(),
                "isRead" to false
            )
            
            notificationsCollection.document(notificationId)
                .set(notificationData)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Delete a notification
     */
    suspend fun deleteNotification(notificationId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            notificationsCollection.document(notificationId)
                .delete()
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Delete all notifications for current user
     */
    suspend fun deleteAllNotifications(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val snapshot = notificationsCollection
                .whereEqualTo("recipientId", currentUserId)
                .get()
                .await()
            
            snapshot.documents.forEach { doc ->
                doc.reference.delete().await()
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Helper function to convert document to Notification
     */
    private suspend fun documentToNotification(data: Map<String, Any>): Notification {
        val senderId = data["senderId"] as? String ?: ""
        
        // Fetch sender user data with caching
        val senderUser = if (senderId.isNotEmpty()) {
            userCache[senderId] ?: run {
                val senderResult = userRepository.getUserProfile(senderId)
                if (senderResult is Result.Success) {
                    userCache[senderId] = senderResult.data
                    senderResult.data
                } else {
                    User(
                        id = senderId,
                        username = "user_$senderId",
                        fullName = "Unknown User",
                        email = ""
                    )
                }
            }
        } else {
            User(
                id = senderId,
                username = "unknown",
                fullName = "Unknown User",
                email = ""
            )
        }
        
        // Handle timestamp safely
        val timestampObj = data["timestamp"]
        val timestamp = when (timestampObj) {
            is com.google.firebase.Timestamp -> timestampObj.toDate().time
            is Long -> timestampObj
            else -> System.currentTimeMillis()
        }
        
        val typeString = data["type"] as? String ?: "FOLLOW"
        val type = try {
            NotificationType.valueOf(typeString)
        } catch (e: Exception) {
            NotificationType.FOLLOW
        }
        
        return Notification(
            id = data["id"] as? String ?: "",
            type = type,
            user = senderUser,
            content = data["content"] as? String ?: "",
            postId = (data["postId"] as? String)?.takeIf { it.isNotEmpty() },
            timestamp = timestamp,
            isRead = data["isRead"] as? Boolean ?: false
        )
    }
}
