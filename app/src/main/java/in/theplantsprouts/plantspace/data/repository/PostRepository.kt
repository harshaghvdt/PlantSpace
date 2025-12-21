package `in`.theplantsprouts.plantspace.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.firebase.FirestoreCollections
import `in`.theplantsprouts.plantspace.data.model.Post
import `in`.theplantsprouts.plantspace.data.model.Comment
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository for Post operations with Firebase Firestore
 */
class PostRepository {
    
    private val firestore = FirebaseConfig.firestore
    private val postsCollection = firestore.collection(FirestoreCollections.POSTS)
    
    /**
     * Create a new post
     */
    suspend fun createPost(
        content: String,
        imageUrls: List<String> = emptyList(),
        hashtags: List<String> = emptyList(),
        location: String? = null
    ): Result<Post> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            // Fetch current user data
            val userDoc = try {
                firestore.collection(FirestoreCollections.USERS)
                    .document(currentUserId)
                    .get()
                    .await()
            } catch (e: Exception) {
                null
            }
            
            val userData = userDoc?.data
            val username = userData?.get("username") as? String ?: "unknown_user"
            val fullName = userData?.get("fullName") as? String ?: "Unknown User"
            
            val postId = postsCollection.document().id
            val timestamp = System.currentTimeMillis()
            
            val postData = hashMapOf(
                "id" to postId,
                "authorId" to currentUserId,
                "authorUsername" to username,
                "authorName" to fullName,
                "content" to content,
                "imageUrls" to imageUrls,
                "timestamp" to timestamp,
                "likes" to 0,
                "comments" to 0,
                "shares" to 0,
                "hashtags" to hashtags.take(10),
                "location" to (location ?: ""),
                "isDeleted" to false
            )
            
            postsCollection.document(postId).set(postData).await()
            
            // Update user's post count only if profile exists
            if (userDoc != null && userDoc.exists()) {
                try {
                    firestore.collection(FirestoreCollections.USERS)
                        .document(currentUserId)
                        .update("postsCount", FieldValue.increment(1))
                        .await()
                } catch (e: Exception) {
                    // Ignore error updating post count
                }
            }

            // Update hashtags collection
            val hashtagsCollection = firestore.collection(FirestoreCollections.HASHTAGS)
            hashtags.take(10).forEach { tag ->
                val cleanTag = if (tag.startsWith("#")) tag else "#$tag"
                val tagId = cleanTag.lowercase()
                val tagDocRef = hashtagsCollection.document(tagId)
                
                firestore.runTransaction { transaction ->
                    val snapshot = transaction.get(tagDocRef)
                    if (snapshot.exists()) {
                        transaction.update(tagDocRef, "count", FieldValue.increment(1))
                        transaction.update(tagDocRef, "lastUsed", timestamp)
                    } else {
                        val newTagData = hashMapOf(
                            "tag" to cleanTag,
                            "tagLower" to tagId,
                            "count" to 1,
                            "lastUsed" to timestamp
                        )
                        transaction.set(tagDocRef, newTagData)
                    }
                }
            }
            
            // Fetch the created post with user details
            getPostById(postId)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get a specific post by ID
     */
    suspend fun getPostById(postId: String): Result<Post> = withContext(Dispatchers.IO) {
        try {
            val document = postsCollection.document(postId).get().await()
            if (document.exists()) {
                val post = documentToPost(document.data ?: emptyMap())
                Result.Success(post)
            } else {
                Result.Error(Exception("Post not found"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get feed posts (real-time updates)
     */
    fun getFeedPosts(limit: Int = 20): Flow<Result<List<Post>>> = callbackFlow {
        val listener = postsCollection
            .whereEqualTo("isDeleted", false)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    // Launch a coroutine to process documents asynchronously
                    CoroutineScope(Dispatchers.IO).launch {
                        val posts = snapshot.documents.mapNotNull { doc ->
                            try {
                                documentToPost(doc.data ?: emptyMap())
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(Result.Success(posts))
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Get posts by a specific user (real-time updates)
     */
    fun getUserPosts(userId: String): Flow<Result<List<Post>>> = callbackFlow {
        val listener = postsCollection
            .whereEqualTo("authorId", userId)
            .whereEqualTo("isDeleted", false)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val posts = snapshot.documents.mapNotNull { doc ->
                            try {
                                documentToPost(doc.data ?: emptyMap())
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(Result.Success(posts))
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }

    /**
     * Get posts liked by a specific user (real-time updates)
     */
    fun getLikedPosts(userId: String): Flow<Result<List<Post>>> = callbackFlow {
        // Query the "likes" collection group where the userId matches
        val listener = firestore.collectionGroup(FirestoreCollections.LIKES)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val posts = snapshot.documents.mapNotNull { likeDoc ->
                            try {
                                // The parent of the like document is the "likes" collection
                                // The parent of the "likes" collection is the post document
                                val postRef = likeDoc.reference.parent.parent
                                if (postRef != null) {
                                    val postDoc = postRef.get().await()
                                    if (postDoc.exists() && postDoc.getBoolean("isDeleted") != true) {
                                        documentToPost(postDoc.data ?: emptyMap())
                                    } else {
                                        null
                                    }
                                } else {
                                    null
                                }
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(Result.Success(posts))
                    }
                }
            }

        awaitClose { listener.remove() }
    }
    
    /**
     * Like/Unlike a post
     */
    suspend fun toggleLike(postId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val postRef = postsCollection.document(postId)
            val likesRef = postRef.collection(FirestoreCollections.LIKES)
            val userLikeDoc = likesRef.document(currentUserId)
            
            val likeExists = userLikeDoc.get().await().exists()
            
            if (likeExists) {
                // Unlike
                userLikeDoc.delete().await()
                postRef.update("likes", FieldValue.increment(-1)).await()
                Result.Success(false)
            } else {
                // Like
                userLikeDoc.set(mapOf(
                    "userId" to currentUserId,
                    "timestamp" to FieldValue.serverTimestamp()
                )).await()
                postRef.update("likes", FieldValue.increment(1)).await()
                Result.Success(true)
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Bookmark/Unbookmark a post
     */
    suspend fun toggleBookmark(postId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val postRef = postsCollection.document(postId)
            val bookmarksRef = postRef.collection(FirestoreCollections.BOOKMARKS)
            val userBookmarkDoc = bookmarksRef.document(currentUserId)
            
            val bookmarkExists = userBookmarkDoc.get().await().exists()
            
            if (bookmarkExists) {
                // Remove bookmark
                userBookmarkDoc.delete().await()
                Result.Success(false)
            } else {
                // Add bookmark
                userBookmarkDoc.set(mapOf(
                    "userId" to currentUserId,
                    "timestamp" to FieldValue.serverTimestamp()
                )).await()
                Result.Success(true)
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get bookmarked posts by a specific user (real-time updates)
     */
    fun getBookmarkedPosts(userId: String): Flow<Result<List<Post>>> = callbackFlow {
        // Query the "bookmarks" collection group where the userId matches
        val listener = firestore.collectionGroup(FirestoreCollections.BOOKMARKS)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val posts = snapshot.documents.mapNotNull { bookmarkDoc ->
                            try {
                                // The parent of the bookmark document is the "bookmarks" collection
                                // The parent of the "bookmarks" collection is the post document
                                val postRef = bookmarkDoc.reference.parent.parent
                                if (postRef != null) {
                                    val postDoc = postRef.get().await()
                                    if (postDoc.exists() && postDoc.getBoolean("isDeleted") != true) {
                                        documentToPost(postDoc.data ?: emptyMap())
                                    } else {
                                        null
                                    }
                                } else {
                                    null
                                }
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(Result.Success(posts))
                    }
                }
            }

        awaitClose { listener.remove() }
    }
    
    /**
     * Add a comment to a post
     */
    suspend fun addComment(postId: String, content: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val postRef = postsCollection.document(postId)
            val commentsRef = postRef.collection(FirestoreCollections.COMMENTS)
            val commentId = commentsRef.document().id
            
            val commentData = hashMapOf(
                "id" to commentId,
                "postId" to postId,
                "authorId" to currentUserId,
                "content" to content,
                "timestamp" to FieldValue.serverTimestamp(),
                "likes" to 0
            )
            
            commentsRef.document(commentId).set(commentData).await()
            postRef.update("comments", FieldValue.increment(1)).await()
            
            Result.Success(commentId)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Delete a post
     */
    suspend fun deletePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            postsCollection.document(postId).update("isDeleted", true).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get trending hashtags
     * Currently returns a mock list, but structured for future backend integration
     */
    suspend fun getTrendingHashtags(): Result<List<Pair<String, Int>>> = withContext(Dispatchers.IO) {
        try {
            val snapshot = firestore.collection(FirestoreCollections.HASHTAGS)
                .orderBy("count", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .await()
            
            val trending = snapshot.documents.mapNotNull { doc ->
                val tag = doc.getString("tag")
                val count = doc.getLong("count")?.toInt()
                if (tag != null && count != null) {
                    tag to count
                } else {
                    null
                }
            }
            
            Result.Success(trending)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Search hashtags
     */
    suspend fun searchHashtags(query: String): Result<List<Pair<String, Int>>> = withContext(Dispatchers.IO) {
        try {
            val cleanQuery = if (query.startsWith("#")) query else "#$query"
            val lowerQuery = cleanQuery.lowercase()
            
            // Search using the lowercase tag field for case-insensitivity
            val snapshot = firestore.collection(FirestoreCollections.HASHTAGS)
                .orderBy("tagLower")
                .startAt(lowerQuery)
                .endAt(lowerQuery + "\uf8ff")
                .limit(10)
                .get()
                .await()
            
            val results = snapshot.documents.mapNotNull { doc ->
                val tag = doc.getString("tag") // Return the display tag
                val count = doc.getLong("count")?.toInt()
                if (tag != null && count != null) {
                    tag to count
                } else {
                    null
                }
            }
            
            Result.Success(results)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Create a new hashtag (add to library)
     */
    /**
     * Create a new hashtag (add to library) calling logic
     * Uses a transaction to ensure no duplicates are created
     */
    suspend fun createHashtag(tag: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanTag = if (tag.startsWith("#")) tag else "#$tag"
            
            // Validate tag length
            if (cleanTag.length > 50) {
                 return@withContext Result.Error(Exception("Hashtag too long (max 50 chars)"))
            }
            
            val tagId = cleanTag.lowercase()
            val tagDocRef = firestore.collection(FirestoreCollections.HASHTAGS).document(tagId)
            
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(tagDocRef)
                
                if (!snapshot.exists()) {
                    val newTagData = hashMapOf(
                        "tag" to cleanTag, // Keep original casing for display
                        "tagLower" to tagId, // Lowercase for search/indexing
                        "count" to 0, 
                        "lastUsed" to System.currentTimeMillis()
                    )
                    transaction.set(tagDocRef, newTagData)
                } else {
                     // If it exists, we just update the lastUsed timestamp to keep it "fresh"
                     // even if not used in a post yet, signifying user interest
                    transaction.update(tagDocRef, "lastUsed", System.currentTimeMillis())
                }
            }.await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Get popular posts (e.g. most liked in last 7 days)
     */
    suspend fun getPopularPosts(limit: Int = 10): Result<List<Post>> = withContext(Dispatchers.IO) {
        try {
            // Simple query: order by likes descending
            val snapshot = postsCollection
                .whereEqualTo("isDeleted", false)
                .orderBy("likes", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            
            val posts = snapshot.documents.mapNotNull { doc ->
                try {
                    documentToPost(doc.data ?: emptyMap())
                } catch (e: Exception) {
                    null
                }
            }
            Result.Success(posts)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Helper function to convert Firestore document to Post object
     */
    private suspend fun documentToPost(data: Map<String, Any>): Post {
        val authorId = data["authorId"] as? String ?: ""
        
        // Fetch author data from Firestore
        val author = try {
            val userDoc = firestore.collection(FirestoreCollections.USERS)
                .document(authorId)
                .get()
                .await()
            
            if (userDoc.exists()) {
                val userData = userDoc.data!!
                User(
                    id = authorId,
                    username = userData["username"] as? String ?: "",
                    fullName = userData["fullName"] as? String ?: "",
                    email = userData["email"] as? String ?: "",
                    bio = userData["bio"] as? String ?: "",
                    profileImageUrl = userData["profileImageUrl"] as? String ?: "",
                    coverImageUrl = userData["coverImageUrl"] as? String ?: "",
                    followersCount = (userData["followersCount"] as? Long)?.toInt() ?: 0,
                    followingCount = (userData["followingCount"] as? Long)?.toInt() ?: 0,
                    postsCount = (userData["postsCount"] as? Long)?.toInt() ?: 0,
                    isVerified = userData["isVerified"] as? Boolean ?: false
                )
            } else {
                // Fallback to basic user data from post
                User(
                    id = authorId,
                    username = data["authorUsername"] as? String ?: "unknown",
                    fullName = data["authorName"] as? String ?: "Unknown User",
                    email = ""
                )
            }
        } catch (e: Exception) {
            // Fallback user data
            User(
                id = authorId,
                username = data["authorUsername"] as? String ?: "unknown",
                fullName = data["authorName"] as? String ?: "Unknown User",
                email = ""
            )
        }
        
        // Check if current user liked this post
        val currentUserId = FirebaseConfig.currentUserId
        val postId = data["id"] as? String ?: ""
        val isLiked = if (currentUserId != null) {
            try {
                val likeDoc = postsCollection.document(postId)
                    .collection(FirestoreCollections.LIKES)
                    .document(currentUserId)
                    .get()
                    .await()
                likeDoc.exists()
            } catch (e: Exception) {
                false
            }
        } else {
            false
        }
        
        // Check if current user bookmarked this post
        val isBookmarked = if (currentUserId != null) {
            try {
                val bookmarkDoc = postsCollection.document(postId)
                    .collection(FirestoreCollections.BOOKMARKS)
                    .document(currentUserId)
                    .get()
                    .await()
                bookmarkDoc.exists()
            } catch (e: Exception) {
                false
            }
        } else {
            false
        }
        
        // Handle timestamp safely
        val timestampObj = data["timestamp"]
        val timestamp = when (timestampObj) {
            is com.google.firebase.Timestamp -> timestampObj.toDate().time
            is Long -> timestampObj
            else -> System.currentTimeMillis()
        }
        
        return Post(
            id = data["id"] as? String ?: "",
            author = author,
            content = data["content"] as? String ?: "",
            imageUrls = (data["imageUrls"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            timestamp = timestamp,
            likes = (data["likes"] as? Long)?.toInt() ?: 0,
            comments = (data["comments"] as? Long)?.toInt() ?: 0,
            shares = (data["shares"] as? Long)?.toInt() ?: 0,
            hashtags = (data["hashtags"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            isLiked = isLiked,
            isBookmarked = isBookmarked
        )
    }
    /**
     * Get comments for a post (real-time updates)
     */
    fun getComments(postId: String): Flow<Result<List<Comment>>> = callbackFlow {
        val listener = postsCollection.document(postId)
            .collection(FirestoreCollections.COMMENTS)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val comments = snapshot.documents.mapNotNull { doc ->
                            try {
                                documentToComment(doc.data ?: emptyMap())
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(Result.Success(comments))
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Report a post
     */
    suspend fun reportPost(postId: String, reason: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val reportId = firestore.collection("reports").document().id
            val reportData = hashMapOf(
                "id" to reportId,
                "postId" to postId,
                "reporterId" to currentUserId,
                "reason" to reason,
                "timestamp" to FieldValue.serverTimestamp(),
                "status" to "pending"
            )
            
            firestore.collection("reports").document(reportId).set(reportData).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Helper function to convert Firestore document to Comment object
     */
    private suspend fun documentToComment(data: Map<String, Any>): Comment {
        val authorId = data["authorId"] as? String ?: ""
        
        // Fetch author data
        val author = try {
            val userDoc = firestore.collection(FirestoreCollections.USERS)
                .document(authorId)
                .get()
                .await()
            
            if (userDoc.exists()) {
                val userData = userDoc.data!!
                User(
                    id = authorId,
                    username = userData["username"] as? String ?: "",
                    fullName = userData["fullName"] as? String ?: "",
                    email = userData["email"] as? String ?: "",
                    bio = userData["bio"] as? String ?: "",
                    profileImageUrl = userData["profileImageUrl"] as? String ?: "",
                    isVerified = userData["isVerified"] as? Boolean ?: false
                )
            } else {
                User(id = authorId, fullName = "Unknown User")
            }
        } catch (e: Exception) {
            User(id = authorId, fullName = "Unknown User")
        }
        
        val timestampObj = data["timestamp"]
        val timestamp = when (timestampObj) {
            is com.google.firebase.Timestamp -> timestampObj.toDate().time
            is Long -> timestampObj
            else -> System.currentTimeMillis()
        }
        
        return Comment(
            id = data["id"] as? String ?: "",
            postId = data["postId"] as? String ?: "",
            author = author,
            content = data["content"] as? String ?: "",
            timestamp = timestamp,
            likes = (data["likes"] as? Long)?.toInt() ?: 0,
            isLiked = false // TODO: Check if liked
        )
    }
}
