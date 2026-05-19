package `in`.theplantsprouts.plantspace.data.repository

import `in`.theplantsprouts.plantspace.data.model.NewsArticle
import `in`.theplantsprouts.plantspace.data.model.NewsSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.util.UUID

/**
 * Repository for fetching and parsing news articles from source URLs
 */
class NewsRepository {

    /**
     * Fetch articles from a news source URL using Jsoup
     */
    suspend fun fetchArticles(source: NewsSource): List<NewsArticle> = withContext(Dispatchers.IO) {
        try {
            val document = Jsoup.connect(source.url)
                .userAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                .timeout(10000)
                .get()

            val articles = mutableListOf<NewsArticle>()

            // Try to find article elements using common selectors
            val articleElements = document.select("article, .article, .post, .entry, .story, .card")

            if (articleElements.isNotEmpty()) {
                for (element in articleElements.take(20)) {
                    val titleEl = element.selectFirst("h1, h2, h3, h4, .title, .headline")
                    val title = titleEl?.text() ?: continue
                    if (title.isBlank()) continue

                    val descEl = element.selectFirst("p, .description, .summary, .excerpt")
                    val description = descEl?.text() ?: ""

                    val linkEl = element.selectFirst("a[href]")
                    val articleUrl = linkEl?.absUrl("href") ?: source.url

                    val imgEl = element.selectFirst("img[src]")
                    val imageUrl = imgEl?.absUrl("src")

                    articles.add(
                        NewsArticle(
                            id = UUID.randomUUID().toString(),
                            sourceId = source.id,
                            sourceName = source.name,
                            title = title,
                            description = description.take(200),
                            imageUrl = imageUrl,
                            url = articleUrl,
                            publishedAt = System.currentTimeMillis()
                        )
                    )
                }
            }

            // Fallback: extract from meta tags and links if no articles found
            if (articles.isEmpty()) {
                val ogTitle = document.selectFirst("meta[property=og:title]")?.attr("content")
                    ?: document.title()
                val ogDesc = document.selectFirst("meta[property=og:description]")?.attr("content")
                    ?: document.selectFirst("meta[name=description]")?.attr("content") ?: ""
                val ogImage = document.selectFirst("meta[property=og:image]")?.attr("content")

                if (ogTitle.isNotBlank()) {
                    articles.add(
                        NewsArticle(
                            id = UUID.randomUUID().toString(),
                            sourceId = source.id,
                            sourceName = source.name,
                            title = ogTitle,
                            description = ogDesc.take(200),
                            imageUrl = ogImage,
                            url = source.url,
                            publishedAt = System.currentTimeMillis()
                        )
                    )
                }

                // Also extract links with headings as potential articles
                val links = document.select("a[href]:has(h2, h3, h4)")
                for (link in links.take(15)) {
                    val linkTitle = link.selectFirst("h2, h3, h4")?.text() ?: continue
                    if (linkTitle.isBlank()) continue

                    val linkUrl = link.absUrl("href")
                    val linkDesc = link.selectFirst("p, span")?.text() ?: ""

                    articles.add(
                        NewsArticle(
                            id = UUID.randomUUID().toString(),
                            sourceId = source.id,
                            sourceName = source.name,
                            title = linkTitle,
                            description = linkDesc.take(200),
                            imageUrl = null,
                            url = linkUrl,
                            publishedAt = System.currentTimeMillis()
                        )
                    )
                }
            }

            articles
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Fetch articles from all provided sources
     */
    suspend fun fetchAllArticles(sources: List<NewsSource>): List<NewsArticle> =
        withContext(Dispatchers.IO) {
            sources.flatMap { source ->
                fetchArticles(source)
            }.sortedByDescending { it.publishedAt }
        }

    /**
     * Extract a readable name from a URL
     */
    fun extractNameFromUrl(url: String): String {
        return try {
            val host = java.net.URI(url).host ?: url
            host.removePrefix("www.")
                .split(".")
                .firstOrNull()
                ?.replaceFirstChar { it.uppercase() }
                ?: url
        } catch (e: Exception) {
            url
        }
    }
}
