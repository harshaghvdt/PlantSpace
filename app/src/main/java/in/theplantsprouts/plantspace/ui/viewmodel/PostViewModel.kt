package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.model.Comment
import `in`.theplantsprouts.plantspace.data.model.Post
import `in`.theplantsprouts.plantspace.data.repository.ImageRepository
import `in`.theplantsprouts.plantspace.data.repository.PostRepository
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel for Post operations
 */
class PostViewModel : ViewModel() {
    
    private val repository = PostRepository()
    private val imageRepository = ImageRepository()
    
    // State for feed posts
    private val _feedPosts = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val feedPosts: StateFlow<Result<List<Post>>> = _feedPosts.asStateFlow()
    
    // State for creating post
    private val _createPostState = MutableStateFlow<Result<Post>?>(null)
    val createPostState: StateFlow<Result<Post>?> = _createPostState.asStateFlow()
    
    // State for post detail
    private val _currentPost = MutableStateFlow<Result<Post>?>(null)
    val currentPost: StateFlow<Result<Post>?> = _currentPost.asStateFlow()

    // Trending hashtags state
    private val _trendingHashtags = MutableStateFlow<Result<List<Pair<String, Int>>>>(Result.Loading)
    val trendingHashtags: StateFlow<Result<List<Pair<String, Int>>>> = _trendingHashtags.asStateFlow()
    
    // Popular posts state
    private val _popularPosts = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val popularPosts: StateFlow<Result<List<Post>>> = _popularPosts.asStateFlow()

    // State for comments
    private val _comments = MutableStateFlow<Result<List<Comment>>>(Result.Loading)
    val comments: StateFlow<Result<List<Comment>>> = _comments.asStateFlow()
    
    // State for user posts
    private val _userPosts = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val userPosts: StateFlow<Result<List<Post>>> = _userPosts.asStateFlow()

    // State for liked posts
    private val _likedPosts = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val likedPosts: StateFlow<Result<List<Post>>> = _likedPosts.asStateFlow()
    
    // State for bookmarked posts
    private val _bookmarkedPosts = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val bookmarkedPosts: StateFlow<Result<List<Post>>> = _bookmarkedPosts.asStateFlow()
    
    init {
        loadFeedPosts()
        loadExploreData()
    }
    
    /**
     * Load feed posts with real-time updates
     */
    fun loadFeedPosts() {
        viewModelScope.launch {
            _feedPosts.value = Result.Loading
            repository.getFeedPosts().collect { result ->
                _feedPosts.value = result
            }
        }
    }

    /**
     * Load explore data (trending hashtags and popular posts)
     */
    fun loadExploreData() {
        viewModelScope.launch {
            _trendingHashtags.value = Result.Loading
            _trendingHashtags.value = repository.getTrendingHashtags()
            
            _popularPosts.value = Result.Loading
            _popularPosts.value = repository.getPopularPosts()
        }
    }

    // State for hashtag search results
    private val _hashtagSearchResults = MutableStateFlow<Result<List<Pair<String, Int>>>?>(null)
    val hashtagSearchResults: StateFlow<Result<List<Pair<String, Int>>>?> = _hashtagSearchResults.asStateFlow()

    /**
     * Search hashtags
     */
    fun searchHashtags(query: String) {
        if (query.isBlank()) {
            _hashtagSearchResults.value = null
            return
        }
        
        viewModelScope.launch {
            _hashtagSearchResults.value = Result.Loading
            _hashtagSearchResults.value = repository.searchHashtags(query)
        }
    }

    /**
     * Create a new hashtag
     */
    fun createHashtag(tag: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.createHashtag(tag)
            if (result is Result.Success) {
                onSuccess()
                // Refresh search to show the new tag
                searchHashtags(tag)
            }
        }
    }
    
    /**
     * Create a new post
     */
    fun createPost(
        content: String,
        hashtags: List<String> = emptyList(),
        location: String? = null,
        imageUri: Uri? = null
    ) {
        viewModelScope.launch {
            _createPostState.value = Result.Loading
            
            val imageUrls = mutableListOf<String>()
            
            if (imageUri != null) {
                val userId = FirebaseConfig.currentUserId
                
                if (userId != null) {
                    // Generate a temporary post ID for the image path
                    val tempPostId = UUID.randomUUID().toString()
                    val path = imageRepository.generatePostImagePath(userId, tempPostId)
                    
                    val uploadResult = imageRepository.uploadImage(imageUri, path)
                    if (uploadResult is Result.Success) {
                        imageUrls.add(uploadResult.data)
                    } else if (uploadResult is Result.Error) {
                        _createPostState.value = Result.Error(uploadResult.exception)
                        return@launch
                    }
                } else {
                    _createPostState.value = Result.Error(Exception("User not authenticated"))
                    return@launch
                }
            }
            
            _createPostState.value = repository.createPost(
                content = content,
                imageUrls = imageUrls,
                hashtags = hashtags,
                location = location
            )
        }
    }
    
    /**
     * Load a specific post
     */
    fun loadPost(postId: String) {
        viewModelScope.launch {
            _currentPost.value = Result.Loading
            val result = repository.getPostById(postId)
            _currentPost.value = result
        }
    }
    
    /**
     * Like/Unlike a post
     */
    fun toggleLike(postId: String) {
        viewModelScope.launch {
            repository.toggleLike(postId)
            // Refresh the post
            loadPost(postId)
        }
    }
    
    /**
     * Add a comment to a post
     */
    fun addComment(postId: String, content: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.addComment(postId, content)
            if (result is Result.Success) {
                onSuccess()
                // Refresh the post to update comment count
                loadPost(postId)
            }
        }
    }

    /**
     * Load comments for a post
     */
    fun loadComments(postId: String) {
        viewModelScope.launch {
            _comments.value = Result.Loading
            repository.getComments(postId).collect { result ->
                _comments.value = result
            }
        }
    }

    /**
     * Report a post
     */
    fun reportPost(postId: String, reason: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.reportPost(postId, reason)
            if (result is Result.Success) {
                onSuccess()
            }
        }
    }
    
    /**
     * Delete a post
     */
    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
            // Reload feed
            loadFeedPosts()
        }
    }
    
    /**
     * Reset create post state
     */
    fun resetCreatePostState() {
        _createPostState.value = null
    }
    
    /**
     * Load user posts
     */
    fun loadUserPosts(userId: String) {
        viewModelScope.launch {
            _userPosts.value = Result.Loading
            repository.getUserPosts(userId).collect { result ->
                _userPosts.value = result
            }
        }
    }

    /**
     * Load posts liked by user
     */
    fun loadLikedPosts(userId: String) {
        viewModelScope.launch {
            _likedPosts.value = Result.Loading
            repository.getLikedPosts(userId).collect { result ->
                _likedPosts.value = result
            }
        }
    }
    
    /**
     * Bookmark/Unbookmark a post
     */
    fun toggleBookmark(postId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(postId)
        }
    }
    
    /**
     * Load bookmarked posts
     */
    fun loadBookmarkedPosts(userId: String) {
        viewModelScope.launch {
            _bookmarkedPosts.value = Result.Loading
            repository.getBookmarkedPosts(userId).collect { result ->
                _bookmarkedPosts.value = result
            }
        }
    }
}
