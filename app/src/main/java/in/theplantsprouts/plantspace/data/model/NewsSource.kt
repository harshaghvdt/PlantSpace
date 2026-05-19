package `in`.theplantsprouts.plantspace.data.model

/**
 * Represents a news source URL added by the user
 */
data class NewsSource(
    val id: String,
    val url: String,
    val name: String,
    val addedAt: Long
)

/**
 * Represents a news article parsed from a source
 */
data class NewsArticle(
    val id: String,
    val sourceId: String,
    val sourceName: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val url: String,
    val publishedAt: Long,
    val isRead: Boolean = false
)
