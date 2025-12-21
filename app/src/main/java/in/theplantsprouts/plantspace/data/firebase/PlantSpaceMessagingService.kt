package `in`.theplantsprouts.plantspace.data.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import `in`.theplantsprouts.plantspace.MainActivity
import `in`.theplantsprouts.plantspace.R

/**
 * Firebase Cloud Messaging Service for PlantSpace
 * Handles push notifications
 */
class PlantSpaceMessagingService : FirebaseMessagingService() {
    
    companion object {
        private const val CHANNEL_ID_MESSAGES = "messages"
        private const val CHANNEL_ID_NOTIFICATIONS = "notifications"
        private const val CHANNEL_ID_UPDATES = "updates"
        
        private const val NOTIFICATION_ID_MESSAGES = 1
        private const val NOTIFICATION_ID_NOTIFICATIONS = 2
        private const val NOTIFICATION_ID_UPDATES = 3
    }
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }
    
    /**
     * Called when a new FCM token is generated
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        android.util.Log.d("FCM", "New token: $token")
        
        // Save token to SharedPreferences
        getSharedPreferences("fcm_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("fcm_token", token)
            .apply()
        
        // Upload token to server
        uploadTokenToServer(token)
    }
    
    /**
     * Called when a message is received
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        android.util.Log.d("FCM", "Message received from: ${remoteMessage.from}")
        
        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            handleDataPayload(remoteMessage.data)
        }
        
        // Handle notification payload
        remoteMessage.notification?.let {
            showNotification(
                title = it.title ?: "PlantSpace",
                body = it.body ?: "",
                data = remoteMessage.data
            )
        }
    }
    
    /**
     * Handle data payload from FCM
     */
    private fun handleDataPayload(data: Map<String, String>) {
        val type = data["type"] ?: return
        
        when (type) {
            "message" -> {
                val senderId = data["senderId"] ?: return
                val senderName = data["senderName"] ?: "Someone"
                val messageContent = data["content"] ?: "New message"
                val conversationId = data["conversationId"] ?: ""
                
                showMessageNotification(
                    senderId = senderId,
                    senderName = senderName,
                    message = messageContent,
                    conversationId = conversationId
                )
            }
            "notification" -> {
                val notificationType = data["notificationType"] ?: return
                val userId = data["userId"] ?: ""
                val userName = data["userName"] ?: "Someone"
                val content = data["content"] ?: ""
                
                showAppNotification(
                    notificationType = notificationType,
                    userId = userId,
                    userName = userName,
                    content = content
                )
            }
            "update" -> {
                val title = data["title"] ?: "PlantSpace Update"
                val message = data["message"] ?: ""
                
                showUpdateNotification(title, message)
            }
        }
    }
    
    /**
     * Show notification
     */
    private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            
            // Add navigation data
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID_NOTIFICATIONS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_NOTIFICATIONS, notificationBuilder.build())
    }
    
    /**
     * Show message notification
     */
    private fun showMessageNotification(
        senderId: String,
        senderName: String,
        message: String,
        conversationId: String
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigation", "chat")
            putExtra("conversationId", conversationId)
            putExtra("senderId", senderId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID_MESSAGES)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(senderName)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_MESSAGES, notificationBuilder.build())
    }
    
    /**
     * Show app notification (likes, comments, follows, etc.)
     */
    private fun showAppNotification(
        notificationType: String,
        userId: String,
        userName: String,
        content: String
    ) {
        val emoji = when (notificationType) {
            "FOLLOW" -> "🪴"
            "LIKE" -> "💧"
            "COMMENT" -> "🌱"
            "MENTION" -> "👋"
            "SHARE" -> "🌿"
            else -> "🔔"
        }
        
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigation", "notifications")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID_NOTIFICATIONS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("$emoji $userName")
            .setContentText(content)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_NOTIFICATIONS, notificationBuilder.build())
    }
    
    /**
     * Show update notification
     */
    private fun showUpdateNotification(title: String, message: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID_UPDATES)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_UPDATES, notificationBuilder.build())
    }
    
    /**
     * Create notification channels
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Messages channel
            val messagesChannel = NotificationChannel(
                CHANNEL_ID_MESSAGES,
                "Messages",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "New message notifications"
                enableVibration(true)
            }
            
            // Notifications channel (likes, comments, follows)
            val notificationsChannel = NotificationChannel(
                CHANNEL_ID_NOTIFICATIONS,
                "Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Activity notifications"
                enableVibration(true)
            }
            
            // Updates channel
            val updatesChannel = NotificationChannel(
                CHANNEL_ID_UPDATES,
                "Updates",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "App updates and announcements"
            }
            
            notificationManager.createNotificationChannel(messagesChannel)
            notificationManager.createNotificationChannel(notificationsChannel)
            notificationManager.createNotificationChannel(updatesChannel)
        }
    }
    
    /**
     * Upload FCM token to server
     */
    private fun uploadTokenToServer(token: String) {
        val currentUserId = FirebaseConfig.currentUserId ?: return
        
        // Store token in Firestore
        FirebaseConfig.firestore
            .collection(FirestoreCollections.USERS)
            .document(currentUserId)
            .update("fcmToken", token)
            .addOnSuccessListener {
                android.util.Log.d("FCM", "Token uploaded successfully")
            }
            .addOnFailureListener { e ->
                android.util.Log.e("FCM", "Failed to upload token: ${e.message}")
            }
    }
}
