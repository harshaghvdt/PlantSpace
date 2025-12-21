package `in`.theplantsprouts.plantspace.data.repository

import com.google.firebase.firestore.FieldValue
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.firebase.FirestoreCollections
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.data.encryption.KeyExchangeService
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository for User operations including follow/unfollow system
 */
class UserRepository {
    
    private val firestore = FirebaseConfig.firestore

    /**
     * Get user profile by ID (one-time fetch)
     */
    suspend fun getUserProfile(userId: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val doc = firestore.collection(FirestoreCollections.USERS)
                .document(userId)
                .get()
                .await()
            
            if (!doc.exists()) {
                return@withContext Result.Error(Exception("User not found"))
            }
            
            val data = doc.data!!
            val isFollowingResult = isFollowing(userId)
            val isFollowing = if (isFollowingResult is Result.Success) isFollowingResult.data else false
            
            val user = User(
                id = userId,
                username = data["username"] as? String ?: "",
                fullName = data["fullName"] as? String ?: "",
                email = data["email"] as? String ?: "",
                bio = data["bio"] as? String ?: "",
                profileImageUrl = data["profileImageUrl"] as? String ?: "",
                coverImageUrl = data["coverImageUrl"] as? String ?: "",
                location = data["location"] as? String ?: "",
                city = data["city"] as? String ?: "",
                state = data["state"] as? String ?: "",
                country = data["country"] as? String ?: "",
                website = data["website"] as? String ?: "",
                plantsGrown = (data["plantsGrown"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                plantsLiked = (data["plantsLiked"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                interests = (data["interests"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                joinDate = data["createdAt"] as? Long ?: System.currentTimeMillis(),
                followersCount = (data["followersCount"] as? Long)?.toInt() ?: 0,
                followingCount = (data["followingCount"] as? Long)?.toInt() ?: 0,
                postsCount = (data["postsCount"] as? Long)?.toInt() ?: 0,
                isVerified = data["isVerified"] as? Boolean ?: false,
                isProfileComplete = data["isProfileComplete"] as? Boolean ?: false,
                phoneNumber = data["phoneNumber"] as? String ?: "",
                experienceLevel = data["experienceLevel"] as? String ?: "",
                purpose = (data["purpose"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                plantZoneBadge = data["plantZoneBadge"] as? String ?: "",
                gardenType = data["gardenType"] as? String ?: "",
                gardeningStyle = data["gardeningStyle"] as? String ?: "",
                socialLinks = (data["socialLinks"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value.toString() } ?: emptyMap(),
                birthday = data["birthday"] as? Long ?: 0,
                gender = data["gender"] as? String ?: "",
                privacySettings = (data["privacySettings"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value as Boolean } ?: emptyMap(),
                isFollowing = isFollowing,
                lastActive = data["lastActive"] as? Long ?: 0
            )
            
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Get user profile by ID (realtime updates)
     */
    fun getUserProfileRealtime(userId: String): Flow<Result<User>> = callbackFlow {
        val listener = firestore.collection(FirestoreCollections.USERS)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null && snapshot.exists()) {
                    val data = snapshot.data!!
                    val user = User(
                        id = userId,
                        username = data["username"] as? String ?: "",
                        fullName = data["fullName"] as? String ?: "",
                        email = data["email"] as? String ?: "",
                        bio = data["bio"] as? String ?: "",
                        profileImageUrl = data["profileImageUrl"] as? String ?: "",
                        coverImageUrl = data["coverImageUrl"] as? String ?: "",
                        location = data["location"] as? String ?: "",
                        city = data["city"] as? String ?: "",
                        state = data["state"] as? String ?: "",
                        country = data["country"] as? String ?: "",
                        website = data["website"] as? String ?: "",
                        plantsGrown = (data["plantsGrown"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        plantsLiked = (data["plantsLiked"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        interests = (data["interests"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        joinDate = data["createdAt"] as? Long ?: System.currentTimeMillis(),
                        followersCount = (data["followersCount"] as? Long)?.toInt() ?: 0,
                        followingCount = (data["followingCount"] as? Long)?.toInt() ?: 0,
                        postsCount = (data["postsCount"] as? Long)?.toInt() ?: 0,
                        isVerified = data["isVerified"] as? Boolean ?: false,
                        isProfileComplete = data["isProfileComplete"] as? Boolean ?: false,
                        phoneNumber = data["phoneNumber"] as? String ?: "",
                        experienceLevel = data["experienceLevel"] as? String ?: "",
                        purpose = (data["purpose"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                        plantZoneBadge = data["plantZoneBadge"] as? String ?: "",
                        gardenType = data["gardenType"] as? String ?: "",
                        gardeningStyle = data["gardeningStyle"] as? String ?: "",
                        socialLinks = (data["socialLinks"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value.toString() } ?: emptyMap(),
                        birthday = data["birthday"] as? Long ?: 0,
                        gender = data["gender"] as? String ?: "",
                        privacySettings = (data["privacySettings"] as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value as Boolean } ?: emptyMap(),
                        isFollowing = false, // Realtime updates for isFollowing might need separate handling or simpler default
                        lastActive = data["lastActive"] as? Long ?: 0
                    )
                    trySend(Result.Success(user))
                } else {
                    trySend(Result.Error(Exception("User not found")))
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateUserProfile(
        userId: String,
        fullName: String? = null,
        username: String? = null,
        bio: String? = null,
        location: String? = null,
        city: String? = null,
        state: String? = null,
        country: String? = null,
        website: String? = null,
        plantsGrown: List<String>? = null,
        plantsLiked: List<String>? = null,
        interests: List<String>? = null,
        profileImageUrl: String? = null,
        coverImageUrl: String? = null,
        phoneNumber: String? = null,
        experienceLevel: String? = null,
        purpose: List<String>? = null,
        plantZoneBadge: String? = null,
        gardenType: String? = null,
        gardeningStyle: String? = null,
        socialLinks: Map<String, String>? = null,
        birthday: Long? = null,
        gender: String? = null,
        privacySettings: Map<String, Boolean>? = null,
        markProfileComplete: Boolean = false
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val updates = mutableMapOf<String, Any>()
            
            fullName?.let { updates["fullName"] = it }
            username?.let { updates["username"] = it }
            bio?.let { updates["bio"] = it }
            location?.let { updates["location"] = it }
            city?.let { updates["city"] = it }
            state?.let { updates["state"] = it }
            country?.let { updates["country"] = it }
            website?.let { updates["website"] = it }
            plantsGrown?.let { updates["plantsGrown"] = it }
            plantsLiked?.let { updates["plantsLiked"] = it }
            interests?.let { updates["interests"] = it }
            profileImageUrl?.let { updates["profileImageUrl"] = it }
            coverImageUrl?.let { updates["coverImageUrl"] = it }
            phoneNumber?.let { updates["phoneNumber"] = it }
            experienceLevel?.let { updates["experienceLevel"] = it }
            purpose?.let { updates["purpose"] = it }
            plantZoneBadge?.let { updates["plantZoneBadge"] = it }
            gardenType?.let { updates["gardenType"] = it }
            gardeningStyle?.let { updates["gardeningStyle"] = it }
            socialLinks?.let { updates["socialLinks"] = it }
            birthday?.let { updates["birthday"] = it }
            gender?.let { updates["gender"] = it }
            privacySettings?.let { updates["privacySettings"] = it }
            
            if (markProfileComplete) {
                updates["isProfileComplete"] = true
            }
            
            updates["lastActive"] = System.currentTimeMillis()
            
            firestore.collection(FirestoreCollections.USERS)
                .document(userId)
                .update(updates)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Check if the current user is following a target user
     */
    suspend fun isFollowing(targetUserId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val currentUserId = FirebaseConfig.currentUserId
        if (currentUserId == null) {
            android.util.Log.d("UserRepository", "isFollowing - User not authenticated")
            return@withContext Result.Error(Exception("User not authenticated"))
        }
        
        try {
            android.util.Log.d("UserRepository", "Checking if $currentUserId follows $targetUserId")
            val doc = firestore.collection(FirestoreCollections.FOLLOWS)
                .document(currentUserId)
                .collection(FirestoreCollections.FOLLOWING)
                .document(targetUserId)
                .get()
                .await()
            
            val isFollowing = doc.exists()
            android.util.Log.d("UserRepository", "isFollowing result for $targetUserId by $currentUserId: $isFollowing")
            Result.Success(isFollowing)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Error checking isFollowing: ${e.message}")
            Result.Error(e)
        }
    }
    
    /**
     * Follow a user
     */
    suspend fun followUser(targetUserId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUserId = FirebaseConfig.currentUserId
        if (currentUserId == null) {
            return@withContext Result.Error(Exception("User not authenticated"))
        }
        
        if (currentUserId == targetUserId) {
            return@withContext Result.Error(Exception("Cannot follow yourself"))
        }
        
        try {
            println("UserRepository: Following user $targetUserId")
            firestore.runTransaction { transaction ->
                // Add to current user's following list
                val currentUserFollowingRef = firestore.collection(FirestoreCollections.FOLLOWS)
                    .document(currentUserId)
                    .collection(FirestoreCollections.FOLLOWING)
                    .document(targetUserId)
                transaction.set(currentUserFollowingRef, mapOf("timestamp" to FieldValue.serverTimestamp()))
                
                // Add to target user's followers list
                val targetUserFollowersRef = firestore.collection(FirestoreCollections.FOLLOWS)
                    .document(targetUserId)
                    .collection(FirestoreCollections.FOLLOWERS)
                    .document(currentUserId)
                transaction.set(targetUserFollowersRef, mapOf("timestamp" to FieldValue.serverTimestamp()))
                
                // Increment following count for current user
                val currentUserRef = firestore.collection(FirestoreCollections.USERS).document(currentUserId)
                transaction.update(currentUserRef, "followingCount", FieldValue.increment(1))
                
                // Increment followers count for target user
                val targetUserRef = firestore.collection(FirestoreCollections.USERS).document(targetUserId)
                transaction.update(targetUserRef, "followersCount", FieldValue.increment(1))
                
                null // Transaction must return a value
            }.await()
            
            android.util.Log.d("UserRepository", "Successfully followed user $targetUserId")
            Result.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Error following user: ${e.message}")
            Result.Error(e)
        }
    }
    
    /**
     * Unfollow a user
     */
    suspend fun unfollowUser(targetUserId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUserId = FirebaseConfig.currentUserId
        if (currentUserId == null) {
            return@withContext Result.Error(Exception("User not authenticated"))
        }
        
        try {
            android.util.Log.d("UserRepository", "Unfollowing user $targetUserId")
            firestore.runTransaction { transaction ->
                // Remove from current user's following list
                val currentUserFollowingRef = firestore.collection(FirestoreCollections.FOLLOWS)
                    .document(currentUserId)
                    .collection(FirestoreCollections.FOLLOWING)
                    .document(targetUserId)
                transaction.delete(currentUserFollowingRef)
                
                // Remove from target user's followers list
                val targetUserFollowersRef = firestore.collection(FirestoreCollections.FOLLOWS)
                    .document(targetUserId)
                    .collection(FirestoreCollections.FOLLOWERS)
                    .document(currentUserId)
                transaction.delete(targetUserFollowersRef)
                
                // Decrement following count for current user
                val currentUserRef = firestore.collection(FirestoreCollections.USERS).document(currentUserId)
                transaction.update(currentUserRef, "followingCount", FieldValue.increment(-1))
                
                // Decrement followers count for target user
                val targetUserRef = firestore.collection(FirestoreCollections.USERS).document(targetUserId)
                transaction.update(targetUserRef, "followersCount", FieldValue.increment(-1))
                
                null // Transaction must return a value
            }.await()
            
            android.util.Log.d("UserRepository", "Successfully unfollowed user $targetUserId")
            Result.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "Error unfollowing user: ${e.message}")
            Result.Error(e)
        }
    }
    
    /**
     * Get list of users that the current user is following
     */
    fun getFollowing(userId: String): Flow<Result<List<User>>> = callbackFlow {
        android.util.Log.d("UserRepository", "getFollowing called for $userId")
        val listener = firestore.collection(FirestoreCollections.FOLLOWS)
            .document(userId)
            .collection(FirestoreCollections.FOLLOWING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("UserRepository", "getFollowing error: ${error.message}")
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val followingIds = snapshot.documents.mapNotNull { it.id }
                    android.util.Log.d("UserRepository", "Found ${followingIds.size} following for $userId")
                    
                    if (followingIds.isEmpty()) {
                        trySend(Result.Success(emptyList()))
                    } else {
                        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val users = followingIds.mapNotNull { id ->
                                    try {
                                        val userDoc = firestore.collection(FirestoreCollections.USERS)
                                            .document(id)
                                            .get()
                                            .await()
                                        
                                        if (userDoc.exists()) {
                                            val data = userDoc.data!!
                                            User(
                                                id = id,
                                                username = data["username"] as? String ?: "",
                                                fullName = data["fullName"] as? String ?: "",
                                                email = data["email"] as? String ?: "",
                                                bio = data["bio"] as? String ?: "",
                                                profileImageUrl = data["profileImageUrl"] as? String ?: "",
                                                isVerified = data["isVerified"] as? Boolean ?: false
                                            )
                                        } else {
                                            android.util.Log.d("UserRepository", "User $id not found in users collection")
                                            null
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("UserRepository", "Error fetching user $id: ${e.message}")
                                        null
                                    }
                                }
                                android.util.Log.d("UserRepository", "Successfully fetched ${users.size} following users")
                                trySend(Result.Success(users))
                            } catch (e: Exception) {
                                android.util.Log.e("UserRepository", "Error processing following list: ${e.message}")
                                trySend(Result.Error(e))
                            }
                        }
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }

    /**
     * Get list of users that are following the current user
     */
    fun getFollowers(userId: String): Flow<Result<List<User>>> = callbackFlow {
        android.util.Log.d("UserRepository", "getFollowers called for $userId")
        val listener = firestore.collection(FirestoreCollections.FOLLOWS)
            .document(userId)
            .collection(FirestoreCollections.FOLLOWERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("UserRepository", "getFollowers error: ${error.message}")
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val followerIds = snapshot.documents.mapNotNull { it.id }
                    android.util.Log.d("UserRepository", "Found ${followerIds.size} followers for $userId")
                    
                    if (followerIds.isEmpty()) {
                        trySend(Result.Success(emptyList()))
                    } else {
                        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val users = followerIds.mapNotNull { id ->
                                    try {
                                        val userDoc = firestore.collection(FirestoreCollections.USERS)
                                            .document(id)
                                            .get()
                                            .await()
                                        
                                        if (userDoc.exists()) {
                                            val data = userDoc.data!!
                                            User(
                                                id = id,
                                                username = data["username"] as? String ?: "",
                                                fullName = data["fullName"] as? String ?: "",
                                                email = data["email"] as? String ?: "",
                                                bio = data["bio"] as? String ?: "",
                                                profileImageUrl = data["profileImageUrl"] as? String ?: "",
                                                isVerified = data["isVerified"] as? Boolean ?: false
                                            )
                                        } else {
                                            android.util.Log.d("UserRepository", "User $id not found in users collection")
                                            null
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("UserRepository", "Error fetching user $id: ${e.message}")
                                        null
                                    }
                                }
                                android.util.Log.d("UserRepository", "Successfully fetched ${users.size} followers")
                                trySend(Result.Success(users))
                            } catch (e: Exception) {
                                android.util.Log.e("UserRepository", "Error processing followers list: ${e.message}")
                                trySend(Result.Error(e))
                            }
                        }
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Search users by username or full name
     */
    suspend fun searchUsers(query: String): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            if (query.isBlank()) {
                return@withContext Result.Success(emptyList())
            }
            
            val queryLower = query.lowercase()
            
            // Search by username
            val usernameResults = firestore.collection(FirestoreCollections.USERS)
                .orderBy("username")
                .startAt(queryLower)
                .endAt(queryLower + "\uf8ff")
                .limit(20)
                .get()
                .await()
            
            val users = usernameResults.documents.mapNotNull { doc ->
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
     * Get suggested users to follow
     */
    suspend fun getSuggestedUsers(limit: Int = 10): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
            if (currentUserId == null) {
                return@withContext Result.Success(emptyList())
            }
            
            // For now, just get some users who are not the current user
            // In a real app, this would be a complex recommendation algorithm
            val snapshot = firestore.collection(FirestoreCollections.USERS)
                .limit(20) // Fetch more to filter
                .get()
                .await()
            
            val users = snapshot.documents.mapNotNull { doc ->
                if (doc.id == currentUserId) return@mapNotNull null
                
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
            }.take(limit)
            
            // Check following status for these users
            val usersWithFollowStatus = users.map { user ->
                val isFollowingResult = isFollowing(user.id)
                if (isFollowingResult is Result.Success && isFollowingResult.data) {
                    user.copy(isFollowing = true)
                } else {
                    user
                }
            }.filter { !it.isFollowing } // Only show users not already followed
            
            Result.Success(usersWithFollowStatus)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Block a user
     */
    suspend fun blockUser(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            // Add to blocked users list
            firestore.collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .update("blockedUsers", FieldValue.arrayUnion(userId))
                .await()
            
            // Also unfollow if following
            unfollowUser(userId)
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Unblock a user
     */
    suspend fun unblockUser(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            firestore.collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .update("blockedUsers", FieldValue.arrayRemove(userId))
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Check if a user is blocked
     */
    suspend fun isUserBlocked(userId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val doc = firestore.collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .get()
                .await()
            
            val blockedUsers = (doc.get("blockedUsers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            Result.Success(blockedUsers.contains(userId))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get list of blocked users
     */
    suspend fun getBlockedUsers(): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val doc = firestore.collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .get()
                .await()
            
            val blockedUserIds = (doc.get("blockedUsers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            
            if (blockedUserIds.isEmpty()) {
                return@withContext Result.Success(emptyList())
            }
            
            val users = blockedUserIds.mapNotNull { userId ->
                try {
                    val userDoc = firestore.collection(FirestoreCollections.USERS)
                        .document(userId)
                        .get()
                        .await()
                    
                    if (userDoc.exists()) {
                        val data = userDoc.data!!
                        User(
                            id = userId,
                            username = data["username"] as? String ?: "",
                            fullName = data["fullName"] as? String ?: "",
                            email = data["email"] as? String ?: "",
                            bio = data["bio"] as? String ?: "",
                            profileImageUrl = data["profileImageUrl"] as? String ?: "",
                            isVerified = data["isVerified"] as? Boolean ?: false
                        )
                    } else {
                        null
                    }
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
     * Get count of blocked users
     */
    suspend fun getBlockedUsersCount(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val doc = firestore.collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .get()
                .await()
            
            val blockedUsers = (doc.get("blockedUsers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            Result.Success(blockedUsers.size)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Update privacy settings
     */
    suspend fun updatePrivacySettings(settings: Map<String, Boolean>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            firestore.collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .update("privacySettings", settings)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    /**
     * Upload user's encryption keys (Identity Key and PreKeys)
     */
    suspend fun uploadEncryptionKeys(keyBundle: KeyExchangeService.KeyBundle): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            // We store keys in a subcollection "keys" under the user document
            // The document ID will be "bundle" as we only need one current bundle per device/user for now
            // In a multi-device future, we'd use deviceId
            
            val keyData = hashMapOf(
                "identityKey" to keyBundle.identityKey,
                "signedPreKey" to keyBundle.signedPreKey,
                "signedPreKeySignature" to keyBundle.signedPreKeySignature,
                "oneTimePreKeys" to keyBundle.oneTimePreKeys,
                "timestamp" to FieldValue.serverTimestamp()
            )
            
            firestore.collection(FirestoreCollections.USERS)
                .document(currentUserId)
                .collection(FirestoreCollections.KEYS)
                .document("bundle")
                .set(keyData, SetOptions.merge())
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get encryption keys for a target user
     */
    suspend fun getUserEncryptionKeys(userId: String): Result<KeyExchangeService.KeyBundle> = withContext(Dispatchers.IO) {
        try {
            val doc = firestore.collection(FirestoreCollections.USERS)
                .document(userId)
                .collection(FirestoreCollections.KEYS)
                .document("bundle")
                .get()
                .await()
            
            if (doc.exists()) {
                val data = doc.data!!
                val identityKey = data["identityKey"] as? String ?: ""
                val signedPreKey = data["signedPreKey"] as? String ?: ""
                val signedPreKeySignature = data["signedPreKeySignature"] as? String ?: ""
                val oneTimePreKeys = (data["oneTimePreKeys"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                
                if (identityKey.isNotEmpty() && signedPreKey.isNotEmpty()) {
                    val bundle = KeyExchangeService.KeyBundle(
                        identityKey = identityKey,
                        signedPreKey = signedPreKey,
                        signedPreKeySignature = signedPreKeySignature,
                        oneTimePreKeys = oneTimePreKeys
                    )
                    Result.Success(bundle)
                } else {
                    Result.Error(Exception("Incomplete key bundle found"))
                }
            } else {
                Result.Error(Exception("Keys not found for user"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
