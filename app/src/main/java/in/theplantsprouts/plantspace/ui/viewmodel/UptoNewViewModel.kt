package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.model.NewsArticle
import `in`.theplantsprouts.plantspace.data.model.NewsSource
import `in`.theplantsprouts.plantspace.data.preferences.UptoNewPreferences
import `in`.theplantsprouts.plantspace.data.repository.NewsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.URI
import java.util.UUID

/**
 * ViewModel for the UptoNew news flashcard feature
 */
class UptoNewViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = UptoNewPreferences(application)
    private val repository = NewsRepository()

    // Sources
    private val _sources = MutableStateFlow<List<NewsSource>>(emptyList())
    val sources: StateFlow<List<NewsSource>> = _sources.asStateFlow()

    // Articles
    private val _articles = MutableStateFlow<List<NewsArticle>>(emptyList())
    val articles: StateFlow<List<NewsArticle>> = _articles.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error message state for user-visible feedback
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Dismissed article IDs (session-only)
    private val dismissedIds = mutableSetOf<String>()

    // Track the current refresh job to prevent overlapping refreshes
    private var refreshJob: Job? = null

    init {
        // Observe sources from preferences
        viewModelScope.launch {
            preferences.sources.collect { sourceList ->
                _sources.value = sourceList
                if (sourceList.isNotEmpty()) {
                    refreshFeed()
                } else {
                    _articles.value = emptyList()
                }
            }
        }

        // Observe read status and update articles accordingly
        viewModelScope.launch {
            preferences.readArticleIds.collect { readIds ->
                _articles.value = _articles.value.map { article ->
                    article.copy(isRead = readIds.contains(article.id))
                }
            }
        }
    }

    /**
     * Add a news source by URL.
     * Validates the URL is a valid HTTP or HTTPS URI before storing.
     */
    fun addSource(url: String) {
        val trimmedUrl = url.trim()
        if (trimmedUrl.isBlank()) return

        val normalizedUrl = if (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
            "https://$trimmedUrl"
        } else {
            trimmedUrl
        }

        // Validate the URL
        if (!isValidSourceUrl(normalizedUrl)) {
            _errorMessage.value = "Invalid URL. Only http and https URLs are allowed."
            return
        }

        val source = NewsSource(
            id = UUID.randomUUID().toString(),
            url = normalizedUrl,
            name = repository.extractNameFromUrl(normalizedUrl),
            addedAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            preferences.addSource(source)
        }
    }

    /**
     * Validate that a URL is a valid HTTP/HTTPS URI and not targeting private IP ranges.
     */
    private fun isValidSourceUrl(url: String): Boolean {
        return try {
            val uri = URI(url)
            val scheme = uri.scheme?.lowercase()
            if (scheme != "http" && scheme != "https") return false

            val host = uri.host ?: return false
            if (host.isBlank()) return false

            // Reject private/reserved IP ranges
            if (isPrivateHost(host)) return false

            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Check if a host is a private/reserved IP address or localhost.
     */
    private fun isPrivateHost(host: String): Boolean {
        val lower = host.lowercase()
        if (lower == "localhost" || lower == "127.0.0.1" || lower == "::1") return true

        // Check for private IPv4 ranges
        val parts = host.split(".")
        if (parts.size == 4) {
            try {
                val first = parts[0].toInt()
                val second = parts[1].toInt()
                // 10.x.x.x
                if (first == 10) return true
                // 172.16.x.x - 172.31.x.x
                if (first == 172 && second in 16..31) return true
                // 192.168.x.x
                if (first == 192 && second == 168) return true
                // 169.254.x.x (link-local)
                if (first == 169 && second == 254) return true
            } catch (e: NumberFormatException) {
                // Not a numeric IP, proceed
            }
        }
        return false
    }

    /**
     * Remove a news source by ID
     */
    fun removeSource(id: String) {
        viewModelScope.launch {
            preferences.removeSource(id)
            // Remove articles from this source
            _articles.value = _articles.value.filter { it.sourceId != id }
        }
    }

    /**
     * Refresh the news feed from all sources.
     * Cancels any in-progress refresh before starting a new one.
     */
    fun refreshFeed() {
        // Cancel any existing refresh to prevent race conditions
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val fetchedArticles = repository.fetchAllArticles(_sources.value)
                _articles.value = fetchedArticles.filter { it.id !in dismissedIds }
                if (fetchedArticles.isEmpty() && _sources.value.isNotEmpty()) {
                    _errorMessage.value = "No articles found. Sources may be unreachable or have no parseable content."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to fetch articles: ${e.localizedMessage ?: "Unknown error"}"
                // Keep existing articles on error
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Mark an article as read
     */
    fun markAsRead(articleId: String) {
        viewModelScope.launch {
            preferences.markArticleRead(articleId)
            _articles.value = _articles.value.map { article ->
                if (article.id == articleId) article.copy(isRead = true) else article
            }
        }
    }

    /**
     * Dismiss an article from the feed (session-only)
     */
    fun dismissArticle(articleId: String) {
        dismissedIds.add(articleId)
        _articles.value = _articles.value.filter { it.id != articleId }
    }

    /**
     * Clear the current error message
     */
    fun clearError() {
        _errorMessage.value = null
    }
}
