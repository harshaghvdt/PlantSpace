package `in`.theplantsprouts.plantspace.data.model

/**
 * Message model for 1:1 chat functionality with advanced features
 */
data class Message(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val imageUrl: String? = null,
    val status: String = "SENT", // SENT, DELIVERED, READ, SENDING
    val encryptionMetadata: Map<String, String> = emptyMap(), // E2EE metadata (senderIdentityKey, senderEphemeralKey, etc.)
    
    // Advanced features
    val reactions: Map<String, List<String>> = emptyMap(), // emoji -> list of user IDs
    val replyToMessageId: String? = null, // ID of message being replied to
    val isEdited: Boolean = false,
    val editedAt: Long? = null,
    val isDeleted: Boolean = false,
    val deletedFor: List<String> = emptyList(), // List of user IDs who deleted this
    val starredBy: List<String> = emptyList(), // List of user IDs who starred this message
    val scheduledFor: Long? = null // Timestamp for scheduled messages
)

/**
 * Conversation model representing a chat thread with advanced features
 */
data class Conversation(
    val id: String,
    val participants: List<User>,
    val lastMessage: Message?,
    val unreadCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    
    // Advanced features
    val pinnedMessageIds: List<String> = emptyList(), // List of pinned message IDs
    val typingUsers: List<String> = emptyList() // User IDs currently typing
)
