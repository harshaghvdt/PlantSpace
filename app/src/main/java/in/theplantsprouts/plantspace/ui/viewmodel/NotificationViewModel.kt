package `in`.theplantsprouts.plantspace.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.model.Notification
import `in`.theplantsprouts.plantspace.data.model.NotificationType
import `in`.theplantsprouts.plantspace.data.repository.NotificationRepository
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Notification operations
 */
class NotificationViewModel : ViewModel() {
    
    private val repository = NotificationRepository()
    
    // State for notifications list
    private val _notifications = MutableStateFlow<Result<List<Notification>>>(Result.Loading)
    val notifications: StateFlow<Result<List<Notification>>> = _notifications.asStateFlow()
    
    // State for unread count
    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()
    
    // State for actions
    private val _actionState = MutableStateFlow<Result<Unit>?>(null)
    val actionState: StateFlow<Result<Unit>?> = _actionState.asStateFlow()
    
    init {
        loadNotifications()
        loadUnreadCount()
    }
    
    /**
     * Load all notifications
     */


    // New notifications (last 24 hours)
    private val _newNotifications = MutableStateFlow<List<Notification>>(emptyList())
    val newNotifications: StateFlow<List<Notification>> = _newNotifications.asStateFlow()

    // Earlier notifications (older than 24 hours)
    private val _earlierNotifications = MutableStateFlow<List<Notification>>(emptyList())
    val earlierNotifications: StateFlow<List<Notification>> = _earlierNotifications.asStateFlow()
    
    /**
     * Load all notifications
     */
    fun loadNotifications() {
        viewModelScope.launch {
            repository.getNotifications().collect { result ->
                _notifications.value = result
                
                // Update unread count when notifications change
                if (result is Result.Success) {
                    val unreadCount = result.data.count { !it.isRead }
                    _unreadCount.value = unreadCount
                    
                    // Categorize notifications
                    val now = System.currentTimeMillis()
                    val twentyFourHoursAgo = now - (24 * 60 * 60 * 1000)
                    
                    _newNotifications.value = result.data.filter { it.timestamp > twentyFourHoursAgo }
                    _earlierNotifications.value = result.data.filter { it.timestamp <= twentyFourHoursAgo }
                } else {
                    _newNotifications.value = emptyList()
                    _earlierNotifications.value = emptyList()
                }
            }
        }
    }
    
    /**
     * Load unread notification count
     */
    fun loadUnreadCount() {
        viewModelScope.launch {
            val result = repository.getUnreadCount()
            if (result is Result.Success) {
                _unreadCount.value = result.data
            }
        }
    }
    
    /**
     * Mark notification as read
     */
    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            _actionState.value = Result.Loading
            val result = repository.markAsRead(notificationId)
            _actionState.value = result
            
            // Reload unread count
            if (result is Result.Success) {
                loadUnreadCount()
            }
            
            // Reset action state after delay
            kotlinx.coroutines.delay(500)
            _actionState.value = null
        }
    }
    
    /**
     * Mark all notifications as read
     */
    fun markAllAsRead() {
        viewModelScope.launch {
            _actionState.value = Result.Loading
            val result = repository.markAllAsRead()
            _actionState.value = result
            
            // Reload unread count
            if (result is Result.Success) {
                _unreadCount.value = 0
            }
            
            // Reset action state after delay
            kotlinx.coroutines.delay(500)
            _actionState.value = null
        }
    }
    
    /**
     * Delete a notification
     */
    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            _actionState.value = Result.Loading
            val result = repository.deleteNotification(notificationId)
            _actionState.value = result
            
            // Reset action state after delay
            kotlinx.coroutines.delay(500)
            _actionState.value = null
        }
    }
    
    /**
     * Delete all notifications
     */
    fun deleteAllNotifications() {
        viewModelScope.launch {
            _actionState.value = Result.Loading
            val result = repository.deleteAllNotifications()
            _actionState.value = result
            
            // Reset action state after delay
            kotlinx.coroutines.delay(500)
            _actionState.value = null
        }
    }
    
    /**
     * Create a notification (for testing or when performing actions)
     */
    fun createNotification(
        recipientId: String,
        type: NotificationType,
        senderId: String,
        content: String,
        postId: String? = null
    ) {
        viewModelScope.launch {
            repository.createNotification(recipientId, type, senderId, content, postId)
        }
    }
    
    /**
     * Refresh notifications
     */
    fun refresh() {
        loadNotifications()
        loadUnreadCount()
    }
}
