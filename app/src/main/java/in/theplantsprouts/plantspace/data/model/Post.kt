package `in`.theplantsprouts.plantspace.data.model

/**
 * Post model (referred to as "Sprout" in PlantSpace)
 */
data class Post(
    val id: String,
    val author: User,
    val content: String,
    val imageUrls: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val hashtags: List<String> = emptyList(),
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false
)
