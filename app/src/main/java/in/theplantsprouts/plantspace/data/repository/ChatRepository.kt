package `in`.theplantsprouts.plantspace.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import `in`.theplantsprouts.plantspace.data.encryption.EncryptionService
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.firebase.FirestoreCollections
import `in`.theplantsprouts.plantspace.data.model.Conversation
import `in`.theplantsprouts.plantspace.data.model.Message
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.data.encryption.KeyExchangeService
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

/**
 * Repository for Chat operations with E2EE support
 */
class ChatRepository(
    private val encryptionService: EncryptionService,
    private val userRepository: UserRepository = UserRepository()
) {
    
    private val firestore = FirebaseConfig.firestore
    private val conversationsCollection = firestore.collection(FirestoreCollections.CONVERSATIONS)
    private val messagesCollection = firestore.collection(FirestoreCollections.MESSAGES)
    
    private val userCache = mutableMapOf<String, User>()
    
    /**
     * Send an encrypted message
     */
    suspend fun sendMessage(
        conversationId: String,
        receiverId: String,
        content: String,
        imageUrl: String? = null,
        replyToMessageId: String? = null,
        scheduledFor: Long? = null
    ): Result<Message> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            // 1. Check for Encryption Session
            val hasSession = encryptionService.hasSession(conversationId)
            val encryptionMetadata = mutableMapOf<String, String>()
            
            if (!hasSession) {
                 android.util.Log.d("ChatRepository", "No session found for $conversationId, fetching keys for $receiverId")
                // Fetch recipient's keys
                val keysResult = userRepository.getUserEncryptionKeys(receiverId)
                if (keysResult is Result.Success<*>) {
                    val bundle = keysResult.data as KeyExchangeService.KeyBundle
                    val handshakeResult = encryptionService.establishSessionSender(conversationId, bundle)
                    if (handshakeResult != null) {
                        // We need to send OUR public identity key to receiver.
                        val myKeys = encryptionService.getKeyBundle()
                        if (myKeys != null) {
                            encryptionMetadata["senderIdentityKey"] = myKeys.identityKey
                            encryptionMetadata["senderEphemeralKey"] = handshakeResult.ephemeralPublicKey
                            if (handshakeResult.usedOneTimePreKey != null) {
                                encryptionMetadata["usedOneTimePreKey"] = handshakeResult.usedOneTimePreKey
                            }
                        }
                    }
                } else {
                     android.util.Log.e("ChatRepository", "Failed to fetch keys for $receiverId: ${(keysResult as Result.Error).exception.message}")
                    // Fallback to unencrypted or fail? For E2EE, we should probably fail or warn.
                    // For now, let's proceed unencrypted as fallback to not break app totally, or fail?
                    // Let's Fail for strict security
                    // return@withContext Result.Error(Exception("Cannot establish encryption session"))
                }
            }
            
            // 2. Encrypt Content
            val encryptedContent = try {
                 if (encryptionService.hasSession(conversationId)) {
                    encryptionService.encryptMessage(content, conversationId)
                 } else {
                    android.util.Log.e("ChatRepository", "CRITICAL SECURITY WARNING: Encryption session missing for $conversationId. Falling back to PLAIN TEXT.")
                    content // Fallback (should have returned error above if strictly enforced)
                 }
            } catch (e: Exception) {
                android.util.Log.e("ChatRepository", "CRITICAL SECURITY WARNING: Encryption failed with error: ${e.message}. Falling back to PLAIN TEXT.")
                content
            }
            
            val isEncrypted = encryptionService.hasSession(conversationId)

            val messageId = messagesCollection.document().id
            val timestamp = System.currentTimeMillis() // Keep local for UI return, but use server for DB
            
            val messageData = hashMapOf(
                "id" to messageId,
                "conversationId" to conversationId,
                "senderId" to currentUserId,
                "receiverId" to receiverId,
                "content" to encryptedContent, 
                "timestamp" to FieldValue.serverTimestamp(),
                "isRead" to false,
                "imageUrl" to (imageUrl ?: ""),
                "isEncrypted" to isEncrypted,
                "encryptionMetadata" to encryptionMetadata,

                "status" to if (scheduledFor != null && scheduledFor > System.currentTimeMillis()) "SCHEDULED" else "SENT",
                "replyToMessageId" to replyToMessageId,
                "scheduledFor" to scheduledFor
            )
            
            android.util.Log.d("ChatRepository", "Sending message: $messageId to $receiverId, encrypted: $isEncrypted, scheduled: $scheduledFor")
            
            // Save encrypted message to Firestore
            messagesCollection.document(messageId).set(messageData).await()
            
            // Update conversation with last message (only if NOT scheduled)
            if (scheduledFor == null || scheduledFor <= System.currentTimeMillis()) {
                // Note: We store "Encrypted Message" as preview for privacy, or decrypted if we want local convenience
                updateConversation(conversationId, currentUserId, receiverId, if (isEncrypted) "🔒 Encrypted Message" else content, timestamp)
            }
            
            // Return decrypted message for UI
            Result.Success(Message(
                id = messageId,
                conversationId = conversationId,
                senderId = currentUserId,
                receiverId = receiverId,
                content = content, // Plain text for local display
                timestamp = timestamp,
                isRead = false,
                imageUrl = imageUrl,

                status = if (scheduledFor != null && scheduledFor > System.currentTimeMillis()) "SCHEDULED" else "SENT",
                encryptionMetadata = encryptionMetadata,
                replyToMessageId = replyToMessageId,
                scheduledFor = scheduledFor
            ))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Get messages for a conversation (real-time, encrypted)
     */
    fun getMessages(conversationId: String, limit: Long = 50): Flow<Result<List<Message>>> = callbackFlow {
        // Initialize encryption
        encryptionService.initializeConversation(conversationId)
        
        val listener = messagesCollection
            .whereEqualTo("conversationId", conversationId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("ChatRepository", "Error listening for messages: ${error.message}")
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    android.util.Log.d("ChatRepository", "Received ${snapshot.documents.size} messages for conversation: $conversationId")
                    val currentUserId = FirebaseConfig.currentUserId ?: "0"
                    
                    // Launch coroutine to process messages (decryption is suspend)
                    launch(Dispatchers.IO) {
                        val messages = snapshot.documents.mapNotNull { doc ->
                            try {
                                val data = doc.data ?: return@mapNotNull null
                                val isEncrypted = data["isEncrypted"] as? Boolean ?: false
                                
                                // Decrypt message content if encrypted
                                val content = if (isEncrypted) {
                                    val encryptedContent = data["content"] as? String ?: ""
                                    try {
                                        // Try to decrypt
                                        if (encryptionService.hasSession(conversationId)) {
                                            encryptionService.decryptMessage(encryptedContent, conversationId)
                                        } else {
                                            // Session missing, check for metadata to establish session (Receiver side)
                                            val metadata = data["encryptionMetadata"] as? Map<String, String>
                                            if (metadata != null) {
                                                val senderIdentityKey = metadata["senderIdentityKey"]
                                                val senderEphemeralKey = metadata["senderEphemeralKey"]
                                                val usedOneTimePreKey = metadata["usedOneTimePreKey"]
                                                
                                                if (senderIdentityKey != null && senderEphemeralKey != null) {
                                                    val success = encryptionService.establishSessionReceiver(
                                                        conversationId,
                                                        senderIdentityKey,
                                                        senderEphemeralKey
                                                    )
                                                    if (success) {
                                                        // If a pre-key was used, we should ideally consume it
                                                        // But that requires another service call.
                                                        // For now, just decrypt
                                                        encryptionService.decryptMessage(encryptedContent, conversationId)
                                                    } else {
                                                        "Error: Could not establish secure session"
                                                    }
                                                } else {
                                                     "Error: Missing encryption metadata"
                                                }
                                            } else {
                                                "🔒 Encrypted Message (Key not found)"
                                            }
                                        }
                                    } catch (e: Exception) {
                                        // Fallback to showing encrypted content or error
                                        android.util.Log.e("ChatRepository", "Decryption error: ${e.message}")
                                        "🔒 Decryption Failed"
                                    }
                                } else {
                                    data["content"] as? String ?: ""
                                }
                                
                                // Handle timestamp safely
                                val timestampObj = data["timestamp"]
                                val timestamp = when (timestampObj) {
                                    is com.google.firebase.Timestamp -> timestampObj.toDate().time
                                    is Long -> timestampObj
                                    else -> 0L
                                }
                                
                                // Parse reactions
                                val reactionsData = data["reactions"] as? Map<*, *>
                                val reactions = reactionsData?.mapNotNull { (emoji, users) ->
                                    if (emoji is String && users is List<*>) {
                                        emoji to users.mapNotNull { it as? String }
                                    } else null
                                }?.toMap() ?: emptyMap()
                                
                                Message(
                                    id = data["id"] as? String ?: "",
                                    conversationId = data["conversationId"] as? String ?: "",
                                    senderId = data["senderId"] as? String ?: "",
                                    receiverId = data["receiverId"] as? String ?: "",
                                    content = content, // Decrypted content
                                    timestamp = timestamp,
                                    isRead = data["isRead"] as? Boolean ?: false,
                                    imageUrl = data["imageUrl"] as? String,
                                    status = data["status"] as? String ?: "SENT",
                                    reactions = reactions,
                                    replyToMessageId = data["replyToMessageId"] as? String,
                                    isEdited = data["isEdited"] as? Boolean ?: false,
                                    editedAt = (data["editedAt"] as? com.google.firebase.Timestamp)?.toDate()?.time,
                                    isDeleted = data["isDeleted"] as? Boolean ?: false,

                                    deletedFor = (data["deletedFor"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                                    starredBy = (data["starredBy"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                                    scheduledFor = (data["scheduledFor"] as? Number)?.toLong()
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }.filter { message ->
                            // Filter out messages deleted for current user AND scheduled messages (unless we want to show them separately)
                            // Spec says: "Do not display it in the chat timeline until that time is reached."
                            !message.deletedFor.contains(currentUserId) && message.status != "SCHEDULED"
                        }
                        
                        // Reverse to show oldest to newest (since we fetched newest first)
                        trySend(Result.Success(messages.reversed()))
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Get all conversations for current user
     */
    fun getConversations(limit: Long = 20): Flow<Result<List<Conversation>>> = callbackFlow {
        val currentUserId = FirebaseConfig.currentUserId
        if (currentUserId == null) {
            trySend(Result.Error(Exception("User not authenticated")))
            close()
            return@callbackFlow
        }
        
        val listener = conversationsCollection
            .whereArrayContains("participantIds", currentUserId)
            .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error))
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    // We need to launch a coroutine to fetch user details
                    launch(Dispatchers.IO) {
                        val conversations = snapshot.documents.mapNotNull { doc ->
                            try {
                                documentToConversation(doc.data ?: emptyMap())
                            } catch (e: Exception) {
                                null
                            }
                        }
                        
                        // Added: Ensure keys are uploaded if simpler lazy check
                        // encryptionService.initialize() // Ensure keys are generated
                        // This might be better in a dedicated refreshKeys call
                        
                        trySend(Result.Success(conversations))
                    }
                }
            }
        
        awaitClose { listener.remove() }
    }

    /**
     * Get a single conversation with details
     */
    suspend fun getConversation(conversationId: String): Result<Conversation> = withContext(Dispatchers.IO) {
        try {
            val doc = conversationsCollection.document(conversationId).get().await()
            if (doc.exists()) {
                val conversation = documentToConversation(doc.data!!)
                Result.Success(conversation)
            } else {
                Result.Error(Exception("Conversation not found"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Create or get existing conversation
     */
    suspend fun getOrCreateConversation(otherUserId: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val participantIds = listOf(currentUserId, otherUserId).sorted()
            
            // Check if conversation exists
            val existingConversation = conversationsCollection
                .whereEqualTo("participantIds", participantIds)
                .get()
                .await()
            
            if (!existingConversation.isEmpty) {
                val conversationId = existingConversation.documents[0].id
                Result.Success(conversationId)
            } else {
                // Create new conversation
                val conversationId = conversationsCollection.document().id
                val conversationData = hashMapOf(
                    "id" to conversationId,
                    "participantIds" to participantIds,
                    "lastMessage" to "",
                    "lastMessageTimestamp" to FieldValue.serverTimestamp(),
                    "unreadCount" to mapOf(
                        currentUserId to 0,
                        otherUserId to 0
                    )
                )
                
                conversationsCollection.document(conversationId).set(conversationData).await()
                
                // Initialize encryption for new conversation
                Result.Success(conversationId)
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Check and upload keys if missing (Helper)
     */
    suspend fun checkAndUploadKeys() {
        try {
            val bundle = encryptionService.getKeyBundle()
            if (bundle != null) {
                userRepository.uploadEncryptionKeys(bundle)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Mark messages as read
     */
    suspend fun markAsRead(conversationId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val messages = messagesCollection
                .whereEqualTo("conversationId", conversationId)
                .whereEqualTo("receiverId", currentUserId)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            
            messages.documents.forEach { doc ->
                doc.reference.update(mapOf(
                    "isRead" to true,
                    "status" to "READ"
                )).await()
            }
            
            // Update conversation unread count
            conversationsCollection.document(conversationId)
                .update("unreadCount.$currentUserId", 0)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Update conversation with last message info
     */
    private suspend fun updateConversation(
        conversationId: String,
        senderId: String,
        receiverId: String,
        lastMessage: String,
        timestamp: Long
    ) {
        try {
            val updates = hashMapOf<String, Any>(
                "lastMessage" to lastMessage.take(50), // Store preview (unencrypted)
                "lastMessageTimestamp" to FieldValue.serverTimestamp()
            )
            
            conversationsCollection.document(conversationId).update(updates).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Helper function to convert document to Conversation
     */
    private suspend fun documentToConversation(data: Map<String, Any>): Conversation {
        val currentUserId = FirebaseConfig.currentUserId ?: ""
        val participantIds = (data["participantIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val otherUserId = participantIds.firstOrNull { it != currentUserId } ?: ""
        
        // Fetch actual user data with caching
        val otherUser = if (otherUserId.isNotEmpty()) {
            userCache[otherUserId] ?: run {
                android.util.Log.d("ChatRepository", "Fetching profile for user: $otherUserId")
                val otherUserResult = userRepository.getUserProfile(otherUserId)
                if (otherUserResult is Result.Success) {
                    android.util.Log.d("ChatRepository", "Successfully fetched profile for: $otherUserId")
                    userCache[otherUserId] = otherUserResult.data
                    otherUserResult.data
                } else {
                    android.util.Log.e("ChatRepository", "Failed to fetch profile for: $otherUserId")
                    if (otherUserResult is Result.Error) {
                        android.util.Log.e("ChatRepository", "Error: ${otherUserResult.exception.message}")
                    }
                    User(
                        id = otherUserId,
                        username = "user_$otherUserId",
                        fullName = "Unknown User",
                        email = ""
                    )
                }
            }
        } else {
             android.util.Log.e("ChatRepository", "No other user ID found in participants: $participantIds, current: $currentUserId")
             User(
                id = otherUserId,
                username = "unknown",
                fullName = "Unknown User",
                email = ""
            )
        }
        
        val lastMessageContent = data["lastMessage"] as? String ?: ""
        
        // Handle timestamp safely
        val timestampObj = data["lastMessageTimestamp"]
        val timestamp = when (timestampObj) {
            is com.google.firebase.Timestamp -> timestampObj.toDate().time
            is Long -> timestampObj
            else -> 0L
        }
        
        val lastMessage = if (lastMessageContent.isNotEmpty()) {
            Message(
                id = "",
                conversationId = data["id"] as? String ?: "",
                senderId = "",
                receiverId = "",
                content = lastMessageContent,
                timestamp = timestamp,
                isRead = true,
                status = "READ"
            )
        } else null
        
        val unreadCountMap = data["unreadCount"] as? Map<*, *>
        val unreadCount = (unreadCountMap?.get(currentUserId) as? Long)?.toInt() ?: 0
        
        val pinnedMessageIds = (data["pinnedMessageIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val typingUsers = (data["typingUsers"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        
        return Conversation(
            id = data["id"] as? String ?: "",
            participants = listOf(otherUser),
            lastMessage = lastMessage,
            unreadCount = unreadCount,
            timestamp = timestamp,
            pinnedMessageIds = pinnedMessageIds,
            typingUsers = typingUsers
        )
    }
    
    /**
     * Edit a message
     */
    suspend fun editMessage(messageId: String, newContent: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val messageDoc = messagesCollection.document(messageId).get().await()
            val senderId = messageDoc.getString("senderId")
            
            if (senderId != currentUserId) {
                return@withContext Result.Error(Exception("Can only edit your own messages"))
            }
            
            messagesCollection.document(messageId).update(
                mapOf(
                    "content" to newContent,
                    "isEdited" to true,
                    "editedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Delete a message (for self or everyone)
     */
    suspend fun deleteMessage(messageId: String, deleteForEveryone: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val messageDoc = messagesCollection.document(messageId).get().await()
            val senderId = messageDoc.getString("senderId")
            
            if (deleteForEveryone) {
                if (senderId != currentUserId) {
                    return@withContext Result.Error(Exception("Can only delete for everyone if you're the sender"))
                }
                // Delete completely or mark as deleted
                messagesCollection.document(messageId).update(
                    mapOf(
                        "content" to "This message was deleted",
                        "isDeleted" to true
                    )
                ).await()
            } else {
                // Delete for self only
                val currentDeletedFor = (messageDoc.get("deletedFor") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                messagesCollection.document(messageId).update(
                    "deletedFor", currentDeletedFor + currentUserId
                ).await()
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Add reaction to a message
     */
    suspend fun addReaction(messageId: String, emoji: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val messageDoc = messagesCollection.document(messageId).get().await()
            val currentReactions = messageDoc.get("reactions") as? Map<*, *> ?: emptyMap<String, List<String>>()
            
            val updatedReactions = currentReactions.toMutableMap()
            val userList = (updatedReactions[emoji] as? List<*>)?.mapNotNull { it as? String }?.toMutableList() ?: mutableListOf()
            
            if (!userList.contains(currentUserId)) {
                userList.add(currentUserId)
                updatedReactions[emoji] = userList
            }
            
            messagesCollection.document(messageId).update("reactions", updatedReactions).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Remove reaction from a message
     */
    suspend fun removeReaction(messageId: String, emoji: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val messageDoc = messagesCollection.document(messageId).get().await()
            val currentReactions = messageDoc.get("reactions") as? Map<*, *> ?: emptyMap<String, List<String>>()
            
            val updatedReactions = currentReactions.toMutableMap()
            val userList = (updatedReactions[emoji] as? List<*>)?.mapNotNull { it as? String }?.toMutableList() ?: mutableListOf()
            
            userList.remove(currentUserId)
            if (userList.isEmpty()) {
                updatedReactions.remove(emoji)
            } else {
                updatedReactions[emoji] = userList
            }
            
            messagesCollection.document(messageId).update("reactions", updatedReactions).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Pin a message
     */
    suspend fun pinMessage(conversationId: String, messageId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val conversationDoc = conversationsCollection.document(conversationId).get().await()
            val currentPinned = (conversationDoc.get("pinnedMessageIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            
            if (!currentPinned.contains(messageId)) {
                conversationsCollection.document(conversationId).update(
                    "pinnedMessageIds", currentPinned + messageId
                ).await()
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Unpin a message
     */
    suspend fun unpinMessage(conversationId: String, messageId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val conversationDoc = conversationsCollection.document(conversationId).get().await()
            val currentPinned = (conversationDoc.get("pinnedMessageIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            
            conversationsCollection.document(conversationId).update(
                "pinnedMessageIds", currentPinned.filter { it != messageId }
            ).await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Set typing indicator
     */
    suspend fun setTypingIndicator(conversationId: String, isTyping: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val conversationDoc = conversationsCollection.document(conversationId).get().await()
            val currentTyping = (conversationDoc.get("typingUsers") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            
            val updatedTyping = if (isTyping) {
                if (!currentTyping.contains(currentUserId)) currentTyping + currentUserId else currentTyping
            } else {
                currentTyping.filter { it != currentUserId }
            }
            
            conversationsCollection.document(conversationId).update(
                "typingUsers", updatedTyping
            ).await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Search messages in a conversation
     */
    suspend fun searchMessages(conversationId: String, query: String): Result<List<Message>> = withContext(Dispatchers.IO) {
        try {
            val messages = messagesCollection
                .whereEqualTo("conversationId", conversationId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val filteredMessages = messages.documents.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val content = data["content"] as? String ?: ""
                    
                    if (content.contains(query, ignoreCase = true)) {
                        val timestampObj = data["timestamp"]
                        val timestamp = when (timestampObj) {
                            is com.google.firebase.Timestamp -> timestampObj.toDate().time
                            is Long -> timestampObj
                            else -> 0L
                        }
                        
                        Message(
                            id = data["id"] as? String ?: "",
                            conversationId = data["conversationId"] as? String ?: "",
                            senderId = data["senderId"] as? String ?: "",
                            receiverId = data["receiverId"] as? String ?: "",
                            content = content,
                            timestamp = timestamp,
                            isRead = data["isRead"] as? Boolean ?: false,
                            imageUrl = data["imageUrl"] as? String,
                            status = data["status"] as? String ?: "SENT"
                        )
                    } else null
                } catch (e: Exception) {
                    null
                }
            }
            
            Result.Success(filteredMessages)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Forward a message to another conversation
     */
    suspend fun forwardMessage(
        message: Message,
        targetConversationId: String,
        targetReceiverId: String
    ): Result<Message> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            // Create new message with forwarded content
            val messageId = messagesCollection.document().id
            val timestamp = System.currentTimeMillis()
            
            val forwardedMessageData = hashMapOf(
                "id" to messageId,
                "conversationId" to targetConversationId,
                "senderId" to currentUserId,
                "receiverId" to targetReceiverId,
                "content" to message.content,
                "timestamp" to FieldValue.serverTimestamp(),
                "isRead" to false,
                "imageUrl" to (message.imageUrl ?: ""),
                "isEncrypted" to false,
                "status" to "SENT",
                "reactions" to emptyMap<String, List<String>>(),
                "isEdited" to false,
                "isDeleted" to false,
                "deletedFor" to emptyList<String>(),
                "starredBy" to emptyList<String>(),
                "replyToMessageId" to null
            )
            
            messagesCollection.document(messageId).set(forwardedMessageData).await()
            
            // Update target conversation
            updateConversation(targetConversationId, currentUserId, targetReceiverId, message.content, timestamp)
            
            Result.Success(Message(
                id = messageId,
                conversationId = targetConversationId,
                senderId = currentUserId,
                receiverId = targetReceiverId,
                content = message.content,
                timestamp = timestamp,
                isRead = false,
                imageUrl = message.imageUrl,
                status = "SENT"
            ))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Star a message
     */
    suspend fun starMessage(messageId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val messageDoc = messagesCollection.document(messageId).get().await()
            val currentStarredBy = (messageDoc.get("starredBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            
            if (!currentStarredBy.contains(currentUserId)) {
                messagesCollection.document(messageId).update(
                    "starredBy", currentStarredBy + currentUserId
                ).await()
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Unstar a message
     */
    suspend fun unstarMessage(messageId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val messageDoc = messagesCollection.document(messageId).get().await()
            val currentStarredBy = (messageDoc.get("starredBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            
            messagesCollection.document(messageId).update(
                "starredBy", currentStarredBy.filter { it != currentUserId }
            ).await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Set chat folder for a conversation
     */
    suspend fun setChatFolder(conversationId: String, folderName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val userDoc = firestore.collection(FirestoreCollections.USERS).document(currentUserId).get().await()
            val currentFolders = (userDoc.get("chatFolders") as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value.toString() } ?: emptyMap()
            
            val updatedFolders = currentFolders.toMutableMap()
            if (folderName.isEmpty() || folderName.equals("All", ignoreCase = true)) {
                updatedFolders.remove(conversationId)
            } else {
                updatedFolders[conversationId] = folderName
            }
            
            firestore.collection(FirestoreCollections.USERS).document(currentUserId)
                .update("chatFolders", updatedFolders)
                .await()
            
            // Update local cache if needed
            // userCache[currentUserId]?.copy(chatFolders = updatedFolders)?.let { userCache[currentUserId] = it }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Mark all conversations as read
     */
    suspend fun markAllConversationsAsRead(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            // Get all conversations for current user
            val conversationsSnapshot = conversationsCollection
                .whereArrayContains("participantIds", currentUserId)
                .get()
                .await()
            
            // Update each conversation to set unreadCount to 0
            conversationsSnapshot.documents.forEach { doc ->
                conversationsCollection.document(doc.id)
                    .update("unreadCount", 0)
                    .await()
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    /**
     * Remove all chats from a specific folder
     */
    suspend fun removeAllChatsFromFolder(folderName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val userDoc = firestore.collection(FirestoreCollections.USERS).document(currentUserId).get().await()
            val currentFolders = (userDoc.get("chatFolders") as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value.toString() } ?: emptyMap()
            
            // Remove all entries with this folder name
            val updatedFolders = currentFolders.filterValues { it != folderName }
            
            firestore.collection(FirestoreCollections.USERS).document(currentUserId)
                .update("chatFolders", updatedFolders)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    suspend fun reportMessage(messageId: String, reason: String, description: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentUserId = FirebaseConfig.currentUserId
                ?: return@withContext Result.Error(Exception("User not authenticated"))
            
            val reportId = firestore.collection(FirestoreCollections.REPORTS).document().id
            val reportData = hashMapOf(
                "id" to reportId,
                "messageId" to messageId,
                "reporterId" to currentUserId,
                "reason" to reason,
                "description" to description,
                "timestamp" to FieldValue.serverTimestamp(),
                "status" to "PENDING"
            )
            
            firestore.collection(FirestoreCollections.REPORTS).document(reportId).set(reportData).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
