package `in`.theplantsprouts.plantspace.data.repository

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.analytics.ktx.logEvent
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.ktx.Firebase
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.model.*
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

/**
 * Repository for Analytics operations
 */
class AnalyticsRepository {
    
    private val firestore = FirebaseConfig.firestore
    private val firebaseAnalytics: FirebaseAnalytics = Firebase.analytics
    private val analyticsCollection = firestore.collection("analytics")
    private val eventsCollection = firestore.collection("analytics_events")
    
    /**
     * Track an event
     */
    suspend fun trackEvent(
        eventType: AnalyticsEventType,
        properties: Map<String, Any> = emptyMap()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId ?: "anonymous"
            
            // Log to Firebase Analytics
            firebaseAnalytics.logEvent(eventType.name.lowercase()) {
                param("user_id", currentUserId)
                properties.forEach { (key, value) ->
                    when (value) {
                        is String -> param(key, value)
                        is Long -> param(key, value)
                        is Double -> param(key, value)
                        is Int -> param(key, value.toLong())
                        else -> param(key, value.toString())
                    }
                }
            }
            
            // Store in Firestore for custom analytics
            val eventId = eventsCollection.document().id
            val event = hashMapOf(
                "id" to eventId,
                "userId" to currentUserId,
                "eventType" to eventType.name,
                "properties" to properties,
                "timestamp" to FieldValue.serverTimestamp(),
                "platform" to "Android"
            )
            
            eventsCollection.document(eventId).set(event).await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("AnalyticsRepository", "Failed to track event: ${e.message}")
            Result.Error(e)
        }
    }
    
    /**
     * Get user analytics
     */
    suspend fun getUserAnalytics(userId: String? = null): Result<UserAnalytics> = withContext(Dispatchers.IO) {
        try {
            val targetUserId = userId ?: FirebaseConfig.currentUserId 
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            // Get user document
            val userDoc = firestore.collection("users")
                .document(targetUserId)
                .get()
                .await()
            
            if (!userDoc.exists()) {
                return@withContext Result.Error(Exception("User not found"))
            }
            
            val userData = userDoc.data ?: emptyMap()
            
            // Get engagement metrics
            val postsCount = userData["postsCount"] as? Long ?: 0
            val followersCount = userData["followersCount"] as? Long ?: 0
            val followingCount = userData["followingCount"] as? Long ?: 0
            
            // Calculate engagement rate
            val engagementRate = if (postsCount > 0 && followersCount > 0) {
                (followersCount.toDouble() / postsCount.toDouble()) * 100
            } else 0.0
            
            // Get additional stats
            val stats = getDetailedUserStats(targetUserId)
            
            val analytics = UserAnalytics(
                userId = targetUserId,
                totalPosts = postsCount.toInt(),
                totalLikes = stats["totalLikes"] as? Int ?: 0,
                totalComments = stats["totalComments"] as? Int ?: 0,
                totalFollowers = followersCount.toInt(),
                totalFollowing = followingCount.toInt(),
                totalMessages = stats["totalMessages"] as? Int ?: 0,
                totalProfileViews = stats["profileViews"] as? Int ?: 0,
                engagementRate = engagementRate,
                activeMinutes = stats["activeMinutes"] as? Long ?: 0,
                lastActive = userData["lastActive"] as? Long ?: 0,
                joinDate = userData["joinDate"] as? Long ?: 0
            )
            
            Result.Success(analytics)
        } catch (e: Exception) {
            android.util.Log.e("AnalyticsRepository", "Failed to get user analytics: ${e.message}")
            Result.Error(e)
        }
    }
    
    /**
     * Get detailed user stats from events
     */
    private suspend fun getDetailedUserStats(userId: String): Map<String, Any> {
        val stats = mutableMapOf<String, Any>()
        
        try {
            // Get events for user
            val events = eventsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            var totalLikes = 0
            var totalComments = 0
            var totalMessages = 0
            var profileViews = 0
            
            events.documents.forEach { doc ->
                val eventType = doc.getString("eventType") ?: ""
                when (eventType) {
                    "POST_LIKE" -> totalLikes++
                    "POST_COMMENT" -> totalComments++
                    "MESSAGE_SEND" -> totalMessages++
                    "PROFILE_VIEW" -> profileViews++
                }
            }
            
            stats["totalLikes"] = totalLikes
            stats["totalComments"] = totalComments
            stats["totalMessages"] = totalMessages
            stats["profileViews"] = profileViews
            stats["activeMinutes"] = 0L // Would need session tracking
            
        } catch (e: Exception) {
            android.util.Log.e("AnalyticsRepository", "Error getting detailed stats: ${e.message}")
        }
        
        return stats
    }
    
    /**
     * Get engagement metrics for a time period
     */
    suspend fun getEngagementMetrics(
        days: Int = 7,
        userId: String? = null
    ): Result<List<EngagementMetrics>> = withContext(Dispatchers.IO) {
        try {
            val targetUserId = userId ?: FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val metrics = mutableListOf<EngagementMetrics>()
            val calendar = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            
            for (i in days - 1 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = dateFormat.format(calendar.time)
                
                // Get events for this day
                val startOfDay = calendar.apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                }.timeInMillis
                
                val endOfDay = calendar.apply {
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                }.timeInMillis
                
                // Count events by type for this day
                val dayMetrics = getDayMetrics(targetUserId, startOfDay, endOfDay)
                
                metrics.add(
                    EngagementMetrics(
                        date = date,
                        likes = dayMetrics["likes"] ?: 0,
                        comments = dayMetrics["comments"] ?: 0,
                        shares = dayMetrics["shares"] ?: 0,
                        profileViews = dayMetrics["profileViews"] ?: 0,
                        newFollowers = dayMetrics["newFollowers"] ?: 0,
                        totalEngagement = dayMetrics.values.sum()
                    )
                )
            }
            
            Result.Success(metrics)
        } catch (e: Exception) {
            android.util.Log.e("AnalyticsRepository", "Failed to get engagement metrics: ${e.message}")
            Result.Error(e)
        }
    }
    
    /**
     * Get metrics for a specific day
     */
    private suspend fun getDayMetrics(userId: String, startTime: Long, endTime: Long): Map<String, Int> {
        val metrics = mutableMapOf<String, Int>()
        
        try {
            // Query events for this user and time period
            val events = eventsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            var likes = 0
            var comments = 0
            var shares = 0
            var profileViews = 0
            var newFollowers = 0
            
            events.documents.forEach { doc ->
                val timestamp = doc.getTimestamp("timestamp")?.toDate()?.time ?: 0L
                if (timestamp in startTime..endTime) {
                    val eventType = doc.getString("eventType") ?: ""
                    when (eventType) {
                        "POST_LIKE" -> likes++
                        "POST_COMMENT" -> comments++
                        "POST_SHARE" -> shares++
                        "PROFILE_VIEW" -> profileViews++
                        "USER_FOLLOW" -> newFollowers++
                    }
                }
            }
            
            metrics["likes"] = likes
            metrics["comments"] = comments
            metrics["shares"] = shares
            metrics["profileViews"] = profileViews
            metrics["newFollowers"] = newFollowers
        } catch (e: Exception) {
            android.util.Log.e("AnalyticsRepository", "Error getting day metrics: ${e.message}")
            // Return zeros on error instead of random data
            metrics["likes"] = 0
            metrics["comments"] = 0
            metrics["shares"] = 0
            metrics["profileViews"] = 0
            metrics["newFollowers"] = 0
        }
        
        return metrics
    }
    
    /**
     * Get content analytics for a post
     */
    suspend fun getContentAnalytics(postId: String): Result<ContentAnalytics> = withContext(Dispatchers.IO) {
        try {
            // Get post document
            val postDoc = firestore.collection("posts")
                .document(postId)
                .get()
                .await()
            
            if (!postDoc.exists()) {
                return@withContext Result.Error(Exception("Post not found"))
            }
            
            val postData = postDoc.data ?: emptyMap()
            
            val likes = (postData["likes"] as? List<*>)?.size ?: 0
            val commentsCount = postData["commentsCount"] as? Long ?: 0
            val sharesCount = postData["sharesCount"] as? Long ?: 0
            val views = postData["views"] as? Long ?: 0
            
            val engagementRate = if (views > 0) {
                ((likes + commentsCount + sharesCount).toDouble() / views.toDouble()) * 100
            } else 0.0
            
            val analytics = ContentAnalytics(
                postId = postId,
                views = views.toInt(),
                likes = likes,
                comments = commentsCount.toInt(),
                shares = sharesCount.toInt(),
                bookmarks = 0, // Would need separate tracking
                reach = views.toInt(),
                engagementRate = engagementRate,
                timestamp = postData["timestamp"] as? Long ?: 0
            )
            
            Result.Success(analytics)
        } catch (e: Exception) {
            android.util.Log.e("AnalyticsRepository", "Failed to get content analytics: ${e.message}")
            Result.Error(e)
        }
    }
    
    /**
     * Track screen view
     */
    fun trackScreenView(screenName: String, screenClass: String) {
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            param(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
        }
    }
    
    /**
     * Set user properties
     */
    fun setUserProperties(properties: Map<String, String>) {
        properties.forEach { (key, value) ->
            firebaseAnalytics.setUserProperty(key, value)
        }
    }
    
    /**
     * Get app-wide analytics summary
     */
    suspend fun getAppAnalytics(): Result<AppAnalytics> = withContext(Dispatchers.IO) {
        try {
            // Get total users count
            val usersSnapshot = firestore.collection("users").get().await()
            val totalUsers = usersSnapshot.size()
            
            // Get active users (active in last 7 days)
            val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
            val activeUsersSnapshot = firestore.collection("users")
                .whereGreaterThan("lastActive", sevenDaysAgo)
                .get()
                .await()
            val activeUsers = activeUsersSnapshot.size()
            
            // Get total posts
            val postsSnapshot = firestore.collection("posts").get().await()
            val totalPosts = postsSnapshot.size()
            
            // Get total messages
            val messagesSnapshot = firestore.collection("messages").get().await()
            val totalMessages = messagesSnapshot.size()
            
            val analytics = AppAnalytics(
                totalUsers = totalUsers,
                activeUsers = activeUsers,
                totalPosts = totalPosts,
                totalMessages = totalMessages,
                totalNotifications = 0,
                averageSessionTime = 0,
                mostActiveTime = "Evening",
                popularHashtags = emptyList(),
                topUsers = emptyList()
            )
            
            Result.Success(analytics)
        } catch (e: Exception) {
            android.util.Log.e("AnalyticsRepository", "Failed to get app analytics: ${e.message}")
            Result.Error(e)
        }
    }
}
