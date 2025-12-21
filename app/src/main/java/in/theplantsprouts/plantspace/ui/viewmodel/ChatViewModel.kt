package `in`.theplantsprouts.plantspace.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.encryption.EncryptionService
import `in`.theplantsprouts.plantspace.data.model.Conversation
import `in`.theplantsprouts.plantspace.data.model.Message
import `in`.theplantsprouts.plantspace.data.repository.ChatRepository
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for Chat operations with E2EE support
 */
class ChatViewModel(application: Application) : AndroidViewModel(application) {
    
    private val encryptionService = EncryptionService(application.applicationContext)
    private val repository = ChatRepository(encryptionService)
    
    // State for conversations list
    private val _conversations = MutableStateFlow<Result<List<Conversation>>>(Result.Loading)
    val conversations: StateFlow<Result<List<Conversation>>> = _conversations.asStateFlow()

    // Derived state for total unread messages
    val totalUnreadMessages: StateFlow<Int> = _conversations
        .map { result ->
            if (result is Result.Success) {
                result.data.sumOf { it.unreadCount }
            } else {
                0
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    // State for current conversation messages
    private val _messages = MutableStateFlow<Result<List<Message>>>(Result.Loading)
    val messages: StateFlow<Result<List<Message>>> = _messages.asStateFlow()
    
    // State for sending message
    private val _sendMessageState = MutableStateFlow<Result<Message>?>(null)
    val sendMessageState: StateFlow<Result<Message>?> = _sendMessageState.asStateFlow()
    
    // State for current conversation details
    private val _currentConversation = MutableStateFlow<Result<Conversation>?>(null)
    val currentConversation: StateFlow<Result<Conversation>?> = _currentConversation.asStateFlow()
    
    // Current conversation ID
    private var currentConversationId: String? = null
    private var messagesJob: kotlinx.coroutines.Job? = null
    
    // Pagination state
    private var messageLimit = 50L
    private var conversationLimit = 20L
    
    init {
        loadConversations()
    }
    
    /**
     * Load all conversations
     */
    /**
     * Load all conversations
     */
    fun loadConversations() {
        viewModelScope.launch {
            repository.getConversations(conversationLimit).collect { result ->
                _conversations.value = result
            }
        }
    }
    
    /**
     * Load more conversations
     */
    fun loadMoreConversations() {
        conversationLimit += 20
        loadConversations()
    }
    
    /**
     * Load messages for a conversation
     */
    fun loadMessages(conversationId: String) {
        // Cancel previous subscription if it exists, to avoid duplicates
        messagesJob?.cancel()
        
        currentConversationId = conversationId
        
        messagesJob = viewModelScope.launch {
            // Initialize encryption for this conversation
            encryptionService.initializeConversation(conversationId)
            
            // Fetch conversation details (including user info)
            val conversationResult = repository.getConversation(conversationId)
            _currentConversation.value = conversationResult
            
            if (conversationResult is Result.Error) {
                android.util.Log.e("ChatViewModel", "Error loading conversation: ${conversationResult.exception.message}")
            }
            
            repository.getMessages(conversationId, messageLimit).collect { result ->
                _messages.value = result
            }
        }
        
        // Mark messages as read (separate job)
        viewModelScope.launch {
            repository.markAsRead(conversationId)
        }
    }
    
    /**
     * Load more messages for current conversation
     */
    fun loadMoreMessages() {
        val conversationId = currentConversationId ?: return
        messageLimit += 50
        
        viewModelScope.launch {
            repository.getMessages(conversationId, messageLimit).collect { result ->
                _messages.value = result
            }
        }
    }
    
    /**
     * Send an encrypted message
     */
    fun sendMessage(
        conversationId: String,
        receiverId: String,
        content: String,
        imageUrl: String? = null,
        replyToMessageId: String? = null,
        scheduledFor: Long? = null
    ) {
        val currentUserId = `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig.currentUserId ?: return
        
        // Optimistic update (only if NOT scheduled)
        val tempMessage = Message(
            id = "temp_${System.currentTimeMillis()}",
            conversationId = conversationId,
            senderId = currentUserId,
            receiverId = receiverId,
            content = content,
            timestamp = System.currentTimeMillis(),
            imageUrl = imageUrl,
            status = if (scheduledFor != null && scheduledFor > System.currentTimeMillis()) "SCHEDULED" else "SENDING",
            replyToMessageId = replyToMessageId,
            scheduledFor = scheduledFor
        )
        
        // Only show optimistic update if not scheduled (or show as scheduled if we had a scheduled tab)
        // Spec: "Do not display it in the chat timeline until that time is reached."
        if (scheduledFor == null || scheduledFor <= System.currentTimeMillis()) {
            updateOptimistically { currentList ->
                currentList + tempMessage
            }
        }

        viewModelScope.launch {
            _sendMessageState.value = Result.Loading
            val result = repository.sendMessage(conversationId, receiverId, content, imageUrl, replyToMessageId, scheduledFor)
            _sendMessageState.value = result
            
            if (result is Result.Error) {
                // If failed, remove the temp message (?) or mark as failed.
                // For now, simpler to just remove or let it persist as confusing state? 
                // Better: The listener won't return it, but our optimistic list has it.
                // We should remove it if we failed.
                updateOptimistically { list -> 
                    list.filter { it.id != tempMessage.id } 
                }
            } else if (result is Result.Success) {
                 // The listener will eventually update the list with the real message.
                 // We don't strictly need to remove the temp one manually if the listener fires quickly.
            }
            
            // Reset send state after a delay
            kotlinx.coroutines.delay(500)
            _sendMessageState.value = null
        }
    }
    
    /**
     * Get or create conversation with another user
     */
    fun getOrCreateConversation(otherUserId: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val result = repository.getOrCreateConversation(otherUserId)
            if (result is Result.Success) {
                onResult(result.data)
            } else {
                onResult(null)
            }
        }
    }
    
    /**
     * Mark conversation messages as read
     */
    fun markAsRead(conversationId: String) {
        viewModelScope.launch {
            repository.markAsRead(conversationId)
        }
    }
    
    /**
     * Clear encryption keys (on logout)
     */
    fun clearEncryptionKeys() {
        encryptionService.clearKeys()
    }
    
    /**
     * Reset messages when leaving chat
     * Note: Only clears the conversation reference, messages persist for better UX
     */
    fun resetMessages() {
        // Don't reset messages state to Loading - keep them cached
        // Just clear the current conversation reference
        _currentConversation.value = null
        currentConversationId = null
    }
    
    /**
     * Edit a message
     */
    fun editMessage(messageId: String, newContent: String) {
        updateOptimistically { list ->
            list.map { msg ->
                if (msg.id == messageId) {
                    msg.copy(content = newContent, isEdited = true)
                } else msg
            }
        }
        
        viewModelScope.launch {
            repository.editMessage(messageId, newContent)
        }
    }
    
    /**
     * Delete a message
     */
    fun deleteMessage(messageId: String, deleteForEveryone: Boolean) {
        // Optimistic update
        updateOptimistically { list ->
            if (deleteForEveryone) {
                // Mark content as deleted
                list.map { if (it.id == messageId) it.copy(content = "This message was deleted", isDeleted = true) else it }
            } else {
                // Remove from list (delete for me)
                list.filter { it.id != messageId }
            }
        }
        
        viewModelScope.launch {
            val result = repository.deleteMessage(messageId, deleteForEveryone)
            if (result is Result.Error) {
                // Revert or error handling? For now, we assume success often or let next refresh fix it.
                // Ideally we'd revert the optimistic change.
            }
        }
    }
    
    /**
     * Add reaction to message
     */
    fun addReaction(messageId: String, emoji: String) {
        val currentUserId = `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig.currentUserId ?: return
        
        updateOptimistically { list ->
            list.map { msg ->
                if (msg.id == messageId) {
                    val currentReactions = msg.reactions.toMutableMap()
                    val users = currentReactions[emoji]?.toMutableList() ?: mutableListOf()
                    if (!users.contains(currentUserId)) {
                        users.add(currentUserId)
                        currentReactions[emoji] = users
                    }
                    msg.copy(reactions = currentReactions)
                } else msg
            }
        }

        viewModelScope.launch {
            repository.addReaction(messageId, emoji)
        }
    }
    
    /**
     * Remove reaction from message
     */
    fun removeReaction(messageId: String, emoji: String) {
        val currentUserId = `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig.currentUserId ?: return
        
        updateOptimistically { list ->
            list.map { msg ->
                if (msg.id == messageId) {
                    val currentReactions = msg.reactions.toMutableMap()
                    val users = currentReactions[emoji]?.toMutableList() ?: mutableListOf()
                    users.remove(currentUserId)
                    if (users.isEmpty()) {
                        currentReactions.remove(emoji)
                    } else {
                        currentReactions[emoji] = users
                    }
                    msg.copy(reactions = currentReactions)
                } else msg
            }
        }

        viewModelScope.launch {
            repository.removeReaction(messageId, emoji)
        }
    }
    
    /**
     * Pin a message
     */
    fun pinMessage(conversationId: String, messageId: String) {
        // Optimistic update (requires conversation object update)
        val currentConv = _currentConversation.value
        if (currentConv is Result.Success) {
            val updatedConv = currentConv.data.copy(
                pinnedMessageIds = currentConv.data.pinnedMessageIds + messageId
            )
            _currentConversation.value = Result.Success(updatedConv)
        }

        viewModelScope.launch {
            repository.pinMessage(conversationId, messageId)
        }
    }
    
    /**
     * Unpin a message
     */
    fun unpinMessage(conversationId: String, messageId: String) {
        val currentConv = _currentConversation.value
        if (currentConv is Result.Success) {
            val updatedConv = currentConv.data.copy(
                pinnedMessageIds = currentConv.data.pinnedMessageIds.filter { it != messageId }
            )
            _currentConversation.value = Result.Success(updatedConv)
        }

        viewModelScope.launch {
            repository.unpinMessage(conversationId, messageId)
        }
    }
    
    /**
     * Set typing indicator
     */
    fun setTyping(conversationId: String, isTyping: Boolean) {
        viewModelScope.launch {
            repository.setTypingIndicator(conversationId, isTyping)
        }
    }
    
    /**
     * Search messages
     */
    fun searchMessages(conversationId: String, query: String, onResult: (List<Message>) -> Unit) {
        viewModelScope.launch {
            val result = repository.searchMessages(conversationId, query)
            if (result is Result.Success) {
                onResult(result.data)
            }
        }
    }
    
    /**
     * Block a user
     */
    fun blockUser(userId: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val userRepository = `in`.theplantsprouts.plantspace.data.repository.UserRepository()
            val result = userRepository.blockUser(userId)
            onComplete(result is Result.Success)
        }
    }
    
    /**
     * Unblock a user
     */
    fun unblockUser(userId: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val userRepository = `in`.theplantsprouts.plantspace.data.repository.UserRepository()
            val result = userRepository.unblockUser(userId)
            onComplete(result is Result.Success)
        }
    }
    
    /**
     * Check if user is blocked
     */
    fun isUserBlocked(userId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val userRepository = `in`.theplantsprouts.plantspace.data.repository.UserRepository()
            val result = userRepository.isUserBlocked(userId)
            if (result is Result.Success) {
                onResult(result.data)
            } else {
                onResult(false)
            }
        }
    }
    /**
     * Star a message
     */
    fun starMessage(messageId: String) {
        val currentUserId = `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig.currentUserId ?: return
        
        updateOptimistically { list ->
            list.map { msg ->
                if (msg.id == messageId) {
                    val currentStarred = msg.starredBy.toMutableList()
                    if (!currentStarred.contains(currentUserId)) {
                        currentStarred.add(currentUserId)
                    }
                    msg.copy(starredBy = currentStarred)
                } else msg
            }
        }
        
        viewModelScope.launch {
            repository.starMessage(messageId)
        }
    }
    
    /**
     * Unstar a message
     */
    fun unstarMessage(messageId: String) {
        val currentUserId = `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig.currentUserId ?: return
        
        updateOptimistically { list ->
            list.map { msg ->
                if (msg.id == messageId) {
                    val currentStarred = msg.starredBy.toMutableList()
                    currentStarred.remove(currentUserId)
                    msg.copy(starredBy = currentStarred)
                } else msg
            }
        }
        
        viewModelScope.launch {
            repository.unstarMessage(messageId)
        }
    }
    
    /**
     * Set chat folder
     */
    fun setChatFolder(conversationId: String, folderName: String) {
        viewModelScope.launch {
            repository.setChatFolder(conversationId, folderName)
        }
    }
    
    /**
     * Mark all conversations as read
     */
    fun markAllAsRead() {
        viewModelScope.launch {
            repository.markAllConversationsAsRead()
        }
    }
    
    /**
     * Remove all chats from a specific folder
     */
    fun removeAllChatsFromFolder(folderName: String) {
        viewModelScope.launch {
            repository.removeAllChatsFromFolder(folderName)
        }
    }
    
    /**
     * Helper for optimistic updates
     */
    private fun updateOptimistically(transform: (List<Message>) -> List<Message>) {
        val currentResult = _messages.value
        if (currentResult is Result.Success) {
            val newList = transform(currentResult.data)
            _messages.value = Result.Success(newList)
        }
    }


    /**
     * Report a message
     */
    fun reportMessage(messageId: String, reason: String, description: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.reportMessage(messageId, reason, description)
            onComplete(result is Result.Success)
        }
    }
}
