package `in`.theplantsprouts.plantspace.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.model.Post
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.repository.SearchRepository
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Search functionality
 */
class SearchViewModel : ViewModel() {
    
    private val repository = SearchRepository()
    
    // Search results for posts
    private val _postsResults = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val postsResults: StateFlow<Result<List<Post>>> = _postsResults.asStateFlow()
    
    // Search results for users
    private val _usersResults = MutableStateFlow<Result<List<User>>>(Result.Loading)
    val usersResults: StateFlow<Result<List<User>>> = _usersResults.asStateFlow()
    
    // Trending hashtags
    private val _trendingHashtags = MutableStateFlow<Result<List<Pair<String, Int>>>>(Result.Loading)
    val trendingHashtags: StateFlow<Result<List<Pair<String, Int>>>> = _trendingHashtags.asStateFlow()
    
    // Plant suggestions for autocomplete
    private val _plantSuggestions = MutableStateFlow<Result<List<String>>>(Result.Loading)
    val plantSuggestions: StateFlow<Result<List<String>>> = _plantSuggestions.asStateFlow()
    
    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    // Search type
    private val _searchType = MutableStateFlow(SearchType.ALL)
    val searchType: StateFlow<SearchType> = _searchType.asStateFlow()
    
    // Advanced Filters State
    private val _filterContentType = MutableStateFlow("Photos")
    val filterContentType: StateFlow<String> = _filterContentType.asStateFlow()

    private val _filterCategory = MutableStateFlow("All Topics")
    val filterCategory: StateFlow<String> = _filterCategory.asStateFlow()

    private val _filterTimePosted = MutableStateFlow("Last Week")
    val filterTimePosted: StateFlow<String> = _filterTimePosted.asStateFlow()

    private val _filterUserType = MutableStateFlow("Everyone")
    val filterUserType: StateFlow<String> = _filterUserType.asStateFlow()

    private val _filterFollowerRange = MutableStateFlow(0f..50000f)
    val filterFollowerRange: StateFlow<ClosedFloatingPointRange<Float>> = _filterFollowerRange.asStateFlow()

    init {
        loadTrendingHashtags()
    }
    
    /**
     * Set search query
     */
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    /**
     * Set search type
     */
    fun setSearchType(type: SearchType) {
        _searchType.value = type
    }

    // Filter Setters
    fun setFilterContentType(type: String) { _filterContentType.value = type }
    fun setFilterCategory(category: String) { _filterCategory.value = category }
    fun setFilterTimePosted(time: String) { _filterTimePosted.value = time }
    fun setFilterUserType(type: String) { _filterUserType.value = type }
    fun setFilterFollowerRange(range: ClosedFloatingPointRange<Float>) { _filterFollowerRange.value = range }

    fun resetFilters() {
        _filterContentType.value = "Photos"
        _filterCategory.value = "All Topics"
        _filterTimePosted.value = "Last Week"
        _filterUserType.value = "Everyone"
        _filterFollowerRange.value = 0f..50000f
    }
    
    /**
     * Perform search based on current type
     */
    fun search(query: String) {
        if (query.isBlank()) {
            clearResults()
            return
        }
        
        _searchQuery.value = query
        
        // Apply filters logic here (mock for now as backend support is needed)
        // In a real app, these filter values would be passed to the repository methods
        
        when (_searchType.value) {
            SearchType.ALL -> searchAll(query)
            SearchType.USERS -> searchUsers(query)
            SearchType.HASHTAGS -> searchHashtags(query)
            SearchType.POSTS -> searchPosts(query)
        }
    }
    
    /**
     * Search all categories
     */
    private fun searchAll(query: String) {
        searchUsers(query)
        if (query.startsWith("#")) {
            searchHashtags(query)
        } else {
            searchPosts(query)
        }
    }
    
    /**
     * Search users by username
     */
    fun searchUsers(query: String) {
        viewModelScope.launch {
            _usersResults.value = Result.Loading
            _usersResults.value = repository.searchUsers(query)
        }
    }
    
    /**
     * Search posts by hashtag
     */
    fun searchHashtags(query: String) {
        viewModelScope.launch {
            _postsResults.value = Result.Loading
            val hashtag = query.removePrefix("#")
            _postsResults.value = repository.searchByHashtag(hashtag)
        }
    }
    
    /**
     * Search posts by content/topic
     */
    fun searchPosts(query: String) {
        viewModelScope.launch {
            _postsResults.value = Result.Loading
            _postsResults.value = repository.searchByContent(query)
        }
    }
    
    /**
     * Search by user ID
     */
    fun searchByUserId(userId: String) {
        viewModelScope.launch {
            _usersResults.value = Result.Loading
            val result = repository.searchByUserId(userId)
            
            when (result) {
                is Result.Success -> {
                    val user = result.data
                    _usersResults.value = if (user != null) {
                        Result.Success(listOf(user))
                    } else {
                        Result.Success(emptyList())
                    }
                }
                is Result.Error -> _usersResults.value = result
                Result.Loading -> _usersResults.value = Result.Loading
            }
        }
    }
    
    /**
     * Load trending hashtags
     */
    fun loadTrendingHashtags() {
        viewModelScope.launch {
            _trendingHashtags.value = Result.Loading
            _trendingHashtags.value = repository.getTrendingHashtags()
        }
    }
    
    /**
     * Search plants for autocomplete
     */
    fun searchPlants(query: String) {
        viewModelScope.launch {
            _plantSuggestions.value = Result.Loading
            _plantSuggestions.value = repository.searchPlants(query)
        }
    }
    
    /**
     * Clear search results
     */
    fun clearResults() {
        _postsResults.value = Result.Success(emptyList())
        _usersResults.value = Result.Success(emptyList())
        _searchQuery.value = ""
    }
}

/**
 * Search types
 */
enum class SearchType {
    ALL,
    USERS,
    HASHTAGS,
    POSTS
}
