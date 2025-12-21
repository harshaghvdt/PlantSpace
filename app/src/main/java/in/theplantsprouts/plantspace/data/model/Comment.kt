package `in`.theplantsprouts.plantspace.data.model

/**
 * Data class representing a Comment (Fertilizer) on a post
 */
data class Comment(
    val id: String = "",
    val postId: String = "",
    val author: User = User(),
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val isLiked: Boolean = false
)
