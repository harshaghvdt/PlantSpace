package `in`.theplantsprouts.plantspace.data.repository

import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.firebase.FirestoreCollections
import `in`.theplantsprouts.plantspace.data.model.Post
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository for Search operations
 * Handles searching for hashtags, topics, and users
 */
class SearchRepository {
    
    private val firestore = FirebaseConfig.firestore
    
    /**
     * Search posts by hashtag
     */
    suspend fun searchByHashtag(hashtag: String): Result<List<Post>> = withContext(Dispatchers.IO) {
        try {
            if (hashtag.isBlank()) {
                return@withContext Result.Success(emptyList())
            }
            
            val cleanHashtag = hashtag.removePrefix("#").lowercase()
            
            val snapshot = firestore.collection(FirestoreCollections.POSTS)
                .whereArrayContains("hashtags", cleanHashtag)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()
            
            val posts = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val authorId = data["authorId"] as? String ?: ""
                    
                    // Create a placeholder User object
                    val author = User(
                        id = authorId,
                        username = data["authorUsername"] as? String ?: "user_$authorId",
                        fullName = data["authorName"] as? String ?: "User",
                        email = "",
                        bio = "",
                        profileImageUrl = data["authorProfileImage"] as? String ?: ""
                    )
                    
                    Post(
                        id = doc.id,
                        author = author,
                        content = data["content"] as? String ?: "",
                        imageUrls = (data["imageUrls"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        timestamp = data["timestamp"] as? Long ?: System.currentTimeMillis(),
                        likes = (data["likes"] as? Long)?.toInt() ?: 0,
                        comments = (data["comments"] as? Long)?.toInt() ?: 0,
                        shares = (data["shares"] as? Long)?.toInt() ?: 0,
                        hashtags = (data["hashtags"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    )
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
     * Search users by username
     */
    suspend fun searchUsers(query: String): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            if (query.isBlank()) {
                return@withContext Result.Success(emptyList())
            }
            
            val queryLower = query.lowercase()
            
            val snapshot = firestore.collection(FirestoreCollections.USERS)
                .orderBy("username")
                .startAt(queryLower)
                .endAt(queryLower + "\uf8ff")
                .limit(20)
                .get()
                .await()
            
            val users = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    User(
                        id = doc.id,
                        username = data["username"] as? String ?: "",
                        fullName = data["fullName"] as? String ?: "",
                        email = data["email"] as? String ?: "",
                        bio = data["bio"] as? String ?: "",
                        profileImageUrl = data["profileImageUrl"] as? String ?: "",
                        followersCount = (data["followersCount"] as? Long)?.toInt() ?: 0,
                        followingCount = (data["followingCount"] as? Long)?.toInt() ?: 0,
                        postsCount = (data["postsCount"] as? Long)?.toInt() ?: 0,
                        isVerified = data["isVerified"] as? Boolean ?: false,
                        isProfileComplete = data["isProfileComplete"] as? Boolean ?: false
                    )
                } catch (e: Exception) {
                    null
                }
            }
            
            Result.Success(users)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Search posts by content (topics/keywords)
     */
    suspend fun searchByContent(query: String): Result<List<Post>> = withContext(Dispatchers.IO) {
        try {
            if (query.isBlank()) {
                return@withContext Result.Success(emptyList())
            }
            
            // Firestore doesn't support full-text search natively
            // This is a simplified approach - for production, use Algolia or ElasticSearch
            val snapshot = firestore.collection(FirestoreCollections.POSTS)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()
            
            val queryLower = query.lowercase()
            
            val posts = snapshot.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val content = (data["content"] as? String ?: "").lowercase()
                    
                    // Filter posts that contain the query
                    if (!content.contains(queryLower)) {
                        return@mapNotNull null
                    }
                    
                    val authorId = data["authorId"] as? String ?: ""
                    
                    // Create a placeholder User object
                    val author = User(
                        id = authorId,
                        username = data["authorUsername"] as? String ?: "user_$authorId",
                        fullName = data["authorName"] as? String ?: "User",
                        email = "",
                        bio = "",
                        profileImageUrl = data["authorProfileImage"] as? String ?: ""
                    )
                    
                    Post(
                        id = doc.id,
                        author = author,
                        content = data["content"] as? String ?: "",
                        imageUrls = (data["imageUrls"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        timestamp = data["timestamp"] as? Long ?: System.currentTimeMillis(),
                        likes = (data["likes"] as? Long)?.toInt() ?: 0,
                        comments = (data["comments"] as? Long)?.toInt() ?: 0,
                        shares = (data["shares"] as? Long)?.toInt() ?: 0,
                        hashtags = (data["hashtags"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    )
                } catch (e: Exception) {
                    null
                }
            }.take(50)
            
            Result.Success(posts)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get trending hashtags
     */
    /**
     * Get trending hashtags
     */
    suspend fun getTrendingHashtags(): Result<List<Pair<String, Int>>> = withContext(Dispatchers.IO) {
        try {
            val snapshot = firestore.collection(FirestoreCollections.HASHTAGS)
                .orderBy("count", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .await()
            
            val trending = snapshot.documents.mapNotNull { doc ->
                val tag = doc.getString("tag")
                val count = doc.getLong("count")?.toInt()
                if (tag != null && count != null) {
                    tag.removePrefix("#") to count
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
     * Search plants (for autocomplete in profile setup)
     */
    suspend fun searchPlants(query: String): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            if (query.isBlank()) {
                return@withContext Result.Success(emptyList())
            }
            
            // Common plant names for autocomplete
            val commonPlants = listOf(
                "Monstera Deliciosa", "Pothos", "Snake Plant", "ZZ Plant",
                "Fiddle Leaf Fig", "Rubber Plant", "Peace Lily", "Spider Plant",
                "Aloe Vera", "Jade Plant", "Succulent", "Cactus",
                "Boston Fern", "Maidenhair Fern", "Bird's Nest Fern",
                "Philodendron", "Dracaena", "Chinese Evergreen",
                "Calathea", "Maranta", "Prayer Plant", "Peperomia",
                "Echeveria", "Haworthia", "String of Pearls",
                "Anthurium", "Orchid", "Bromeliad", "Air Plant",
                "English Ivy", "Hoya", "Begonia", "African Violet"
            )
            
            val queryLower = query.lowercase()
            val filtered = commonPlants.filter { 
                it.lowercase().contains(queryLower) 
            }.take(10)
            
            Result.Success(filtered)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Search by user ID
     */
    suspend fun searchByUserId(userId: String): Result<User?> = withContext(Dispatchers.IO) {
        try {
            val doc = firestore.collection(FirestoreCollections.USERS)
                .document(userId)
                .get()
                .await()
            
            if (!doc.exists()) {
                return@withContext Result.Success(null)
            }
            
            val data = doc.data!!
            val user = User(
                id = doc.id,
                username = data["username"] as? String ?: "",
                fullName = data["fullName"] as? String ?: "",
                email = data["email"] as? String ?: "",
                bio = data["bio"] as? String ?: "",
                profileImageUrl = data["profileImageUrl"] as? String ?: "",
                coverImageUrl = data["coverImageUrl"] as? String ?: "",
                location = data["location"] as? String ?: "",
                followersCount = (data["followersCount"] as? Long)?.toInt() ?: 0,
                followingCount = (data["followingCount"] as? Long)?.toInt() ?: 0,
                postsCount = (data["postsCount"] as? Long)?.toInt() ?: 0,
                isVerified = data["isVerified"] as? Boolean ?: false,
                isProfileComplete = data["isProfileComplete"] as? Boolean ?: false
            )
            
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
