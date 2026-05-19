package `in`.theplantsprouts.plantspace.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import `in`.theplantsprouts.plantspace.data.model.NewsSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore for UptoNew preferences (news sources and read articles)
 */
private val Context.uptoNewDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "uptonew_preferences"
)

class UptoNewPreferences(private val context: Context) {

    private val gson = Gson()

    /**
     * Get saved news sources as Flow
     */
    val sources: Flow<List<NewsSource>> = context.uptoNewDataStore.data
        .map { preferences ->
            val json = preferences[SOURCES_KEY] ?: "[]"
            val type = object : TypeToken<List<NewsSource>>() {}.type
            try {
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }

    /**
     * Get read article IDs as Flow
     */
    val readArticleIds: Flow<Set<String>> = context.uptoNewDataStore.data
        .map { preferences ->
            preferences[READ_ARTICLES_KEY] ?: emptySet()
        }

    /**
     * Add a new news source
     */
    suspend fun addSource(source: NewsSource) {
        context.uptoNewDataStore.edit { preferences ->
            val json = preferences[SOURCES_KEY] ?: "[]"
            val type = object : TypeToken<List<NewsSource>>() {}.type
            val currentSources: MutableList<NewsSource> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            currentSources.add(source)
            preferences[SOURCES_KEY] = gson.toJson(currentSources)
        }
    }

    /**
     * Remove a news source by ID
     */
    suspend fun removeSource(id: String) {
        context.uptoNewDataStore.edit { preferences ->
            val json = preferences[SOURCES_KEY] ?: "[]"
            val type = object : TypeToken<List<NewsSource>>() {}.type
            val currentSources: MutableList<NewsSource> = try {
                gson.fromJson(json, type) ?: mutableListOf()
            } catch (e: Exception) {
                mutableListOf()
            }
            currentSources.removeAll { it.id == id }
            preferences[SOURCES_KEY] = gson.toJson(currentSources)
        }
    }

    /**
     * Mark an article as read.
     * Caps the stored set at MAX_READ_ARTICLES to prevent unbounded growth.
     */
    suspend fun markArticleRead(articleId: String) {
        context.uptoNewDataStore.edit { preferences ->
            val currentIds = preferences[READ_ARTICLES_KEY] ?: emptySet()
            val updatedIds = currentIds + articleId
            // If the set exceeds the cap, keep only the most recent entries.
            // Since sets are unordered, we drop arbitrary entries to stay within the limit.
            preferences[READ_ARTICLES_KEY] = if (updatedIds.size > MAX_READ_ARTICLES) {
                updatedIds.toList().takeLast(MAX_READ_ARTICLES).toSet()
            } else {
                updatedIds
            }
        }
    }

    companion object {
        private val SOURCES_KEY = stringPreferencesKey("news_sources")
        private val READ_ARTICLES_KEY = stringSetPreferencesKey("read_article_ids")
        private const val MAX_READ_ARTICLES = 500
    }
}
