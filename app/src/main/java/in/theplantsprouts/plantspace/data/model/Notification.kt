package `in`.theplantsprouts.plantspace.data.model

/**
 * Notification types in PlantSpace
 */
enum class NotificationType {
    FOLLOW,          // Someone followed you
    LIKE,            // Someone watered your sprout
    COMMENT,         // Someone fertilized your sprout
    MENTION,         // Someone mentioned you
    MESSAGE,         // New message
    SHARE,           // Someone propagated your sprout
    SYSTEM           // System notification (e.g. watering reminder)
}

/**
 * Notification model
 */
data class Notification(
    val id: String,
    val type: NotificationType,
    val user: User,
    val content: String,
    val postId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
