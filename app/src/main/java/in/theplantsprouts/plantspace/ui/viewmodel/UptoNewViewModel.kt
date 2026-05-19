package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.model.NewsArticle
import `in`.theplantsprouts.plantspace.data.model.NewsSource
import `in`.theplantsprouts.plantspace.data.preferences.UptoNewPreferences
import `in`.theplantsprouts.plantspace.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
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

    // Dismissed article IDs (session-only)
    private val dismissedIds = mutableSetOf<String>()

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
     * Add a news source by URL
     */
    fun addSource(url: String) {
        val trimmedUrl = url.trim()
        if (trimmedUrl.isBlank()) return

        val normalizedUrl = if (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
            "https://$trimmedUrl"
        } else {
            trimmedUrl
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
     * Refresh the news feed from all sources
     */
    fun refreshFeed() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val fetchedArticles = repository.fetchAllArticles(_sources.value)
                _articles.value = fetchedArticles.filter { it.id !in dismissedIds }
            } catch (e: Exception) {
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
}
