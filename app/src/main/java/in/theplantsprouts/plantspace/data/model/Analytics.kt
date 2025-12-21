package `in`.theplantsprouts.plantspace.data.model

/**
 * Analytics Event Types
 */
enum class AnalyticsEventType {
    // User events
    USER_SIGNUP,
    USER_LOGIN,
    USER_LOGOUT,
    PROFILE_VIEW,
    PROFILE_EDIT,
    
    // Post events
    POST_CREATE,
    POST_VIEW,
    POST_LIKE,
    POST_UNLIKE,
    POST_COMMENT,
    POST_SHARE,
    POST_BOOKMARK,
    
    // Message events
    MESSAGE_SEND,
    MESSAGE_VIEW,
    CONVERSATION_START,
    
    // Search events
    SEARCH_QUERY,
    SEARCH_RESULT_CLICK,
    
    // Follow events
    USER_FOLLOW,
    USER_UNFOLLOW,
    
    // Settings events
    SETTINGS_CHANGE,
    NOTIFICATION_SETTINGS,
    
    // App events
    APP_OPEN,
    APP_CLOSE,
    SCREEN_VIEW,
    
    // Feature usage
    CAMERA_USED,
    IMAGE_UPLOAD,
    HASHTAG_CLICK,
    MENTION_CLICK
}

/**
 * Analytics Event Model
 */
data class AnalyticsEvent(
    val id: String = "",
    val userId: String = "",
    val eventType: AnalyticsEventType,
    val eventName: String = "",
    val properties: Map<String, Any> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis(),
    val sessionId: String = "",
    val platform: String = "Android",
    val appVersion: String = ""
)

/**
 * User Analytics Summary
 */
data class UserAnalytics(
    val userId: String = "",
    val totalPosts: Int = 0,
    val totalLikes: Int = 0,
    val totalComments: Int = 0,
    val totalFollowers: Int = 0,
    val totalFollowing: Int = 0,
    val totalMessages: Int = 0,
    val totalProfileViews: Int = 0,
    val engagementRate: Double = 0.0,
    val activeMinutes: Long = 0,
    val lastActive: Long = 0,
    val joinDate: Long = 0
)

/**
 * App Analytics Summary
 */
data class AppAnalytics(
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val totalPosts: Int = 0,
    val totalMessages: Int = 0,
    val totalNotifications: Int = 0,
    val averageSessionTime: Long = 0,
    val mostActiveTime: String = "",
    val popularHashtags: List<String> = emptyList(),
    val topUsers: List<String> = emptyList()
)

/**
 * Content Analytics
 */
data class ContentAnalytics(
    val postId: String = "",
    val views: Int = 0,
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val bookmarks: Int = 0,
    val reach: Int = 0,
    val engagementRate: Double = 0.0,
    val timestamp: Long = 0
)

/**
 * Engagement Metrics
 */
data class EngagementMetrics(
    val date: String = "",
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val profileViews: Int = 0,
    val newFollowers: Int = 0,
    val totalEngagement: Int = 0
)

/**
 * Session Analytics
 */
data class SessionAnalytics(
    val sessionId: String = "",
    val userId: String = "",
    val startTime: Long = 0,
    val endTime: Long = 0,
    val duration: Long = 0,
    val screensVisited: List<String> = emptyList(),
    val actionsPerformed: Int = 0
)

/**
 * Growth Analytics
 */
data class GrowthAnalytics(
    val period: String = "", // daily, weekly, monthly
    val newUsers: Int = 0,
    val activeUsers: Int = 0,
    val retainedUsers: Int = 0,
    val churnedUsers: Int = 0,
    val growthRate: Double = 0.0
)
