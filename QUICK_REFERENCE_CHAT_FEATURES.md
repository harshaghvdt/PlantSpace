# Quick Reference - PlantSpace Chat Features

## 🎯 Feature Access Guide

| Feature | How to Access | Visual Indicator |
|---------|--------------|------------------|
| **Reactions** | Long-press → React → Choose emoji | Emoji bubbles below message |
| **Edit** | Long-press → Edit → Modify → Save | "edited" label |
| **Delete** | Long-press → Delete → Choose type | "This message was deleted" |
| **Reply** | Long-press → Reply → Type → Send | Reply preview above input |
| **Pin** | Long-press → Pin | Banner at top of chat |
| **Copy** | Long-press → Copy | Toast: "Copied to clipboard" |
| **Forward** | Long-press → Forward | Toast notification |
| **Search** | Tap 🔍 icon | Search bar appears |
| **Typing** | Start typing | "typing..." below name |
| **Last Seen** | Automatic | "Active Xm ago" below name |
| **Block User** | Tap ⋮ → Block → Confirm | Redirects to messages list |
| **Options Menu** | Tap ⋮ (3 dots) | Dialog with options |

---

## 🔧 Developer Cheat Sheet

### Key Methods

#### ChatViewModel
```kotlin
// Message operations
viewModel.editMessage(messageId, newContent)
viewModel.deleteMessage(messageId, deleteForEveryone)
viewModel.addReaction(messageId, emoji)
viewModel.removeReaction(messageId, emoji)
viewModel.pinMessage(conversationId, messageId)
viewModel.unpinMessage(conversationId, messageId)

// User operations
viewModel.setTyping(conversationId, isTyping)
viewModel.blockUser(userId) { success -> }
viewModel.unblockUser(userId) { success -> }

// Utilities
viewModel.searchMessages(conversationId, query) { results -> }
```

#### ChatRepository
```kotlin
// All operations return Result<T>
suspend fun editMessage(messageId: String, newContent: String): Result<Unit>
suspend fun deleteMessage(messageId: String, deleteForEveryone: Boolean): Result<Unit>
suspend fun addReaction(messageId: String, emoji: String): Result<Unit>
suspend fun removeReaction(messageId: String, emoji: String): Result<Unit>
suspend fun pinMessage(conversationId: String, messageId: String): Result<Unit>
suspend fun unpinMessage(conversationId: String, messageId: String): Result<Unit>
suspend fun setTypingIndicator(conversationId: String, isTyping: Boolean): Result<Unit>
suspend fun searchMessages(conversationId: String, query: String): Result<List<Message>>
suspend fun forwardMessage(message: Message, targetConversationId: String, targetReceiverId: String): Result<Message>
```

#### UserRepository
```kotlin
suspend fun blockUser(userId: String): Result<Unit>
suspend fun unblockUser(userId: String): Result<Unit>
suspend fun isUserBlocked(userId: String): Result<Boolean>
```

---

## 📱 UI Components Reference

### Import Statement
```kotlin
import `in`.theplantsprouts.plantspace.ui.screens.messages.*
```

### Available Components

#### 1. MessageActionsDialog
```kotlin
MessageActionsDialog(
    message = message,
    isFromCurrentUser = isFromCurrentUser,
    onDismiss = { },
    onCopy = { },
    onReply = { },
    onEdit = { },
    onDelete = { },
    onReact = { },
    onPin = { },
    onForward = { }
)
```

#### 2. DeleteConfirmationDialog
```kotlin
DeleteConfirmationDialog(
    isFromCurrentUser = true/false,
    onDismiss = { },
    onDeleteForMe = { },
    onDeleteForEveryone = { }
)
```

#### 3. EditMessageDialog
```kotlin
EditMessageDialog(
    message = message,
    onDismiss = { },
    onSave = { newContent -> }
)
```

#### 4. EmojiPickerDialog
```kotlin
EmojiPickerDialog(
    onDismiss = { },
    onEmojiSelected = { emoji -> }
)
```

#### 5. ReplyPreview
```kotlin
ReplyPreview(
    message = replyToMessage,
    onDismiss = { }
)
```

#### 6. ReactionsDisplay
```kotlin
ReactionsDisplay(
    reactions = message.reactions,
    currentUserId = currentUserId,
    onReactionClick = { emoji -> }
)
```

#### 7. MessageSearchBar
```kotlin
MessageSearchBar(
    query = searchQuery,
    onQueryChange = { query -> },
    onClose = { }
)
```

#### 8. PinnedMessagesBanner
```kotlin
PinnedMessagesBanner(
    pinnedMessages = pinnedMessagesList,
    onMessageClick = { message -> },
    onUnpin = { message -> }
)
```

#### 9. BlockUserDialog
```kotlin
BlockUserDialog(
    userName = "John Doe",
    isBlocked = false,
    onDismiss = { },
    onConfirm = { }
)
```

#### 10. ChatOptionsDialog
```kotlin
ChatOptionsDialog(
    userName = "John Doe",
    isBlocked = false,
    onDismiss = { },
    onBlockUser = { },
    onClearChat = { },
    onExportChat = { }
)
```

---

## 🗄️ Data Models

### Message Fields
```kotlin
data class Message(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean,
    val imageUrl: String?,
    val status: String,                      // "SENDING", "SENT", "DELIVERED", "READ"
    val reactions: Map<String, List<String>>, // emoji -> list of user IDs
    val replyToMessageId: String?,
    val isEdited: Boolean,
    val editedAt: Long?,
    val isDeleted: Boolean,
    val deletedFor: List<String>             // User IDs who deleted
)
```

### Conversation Fields
```kotlin
data class Conversation(
    val id: String,
    val participants: List<User>,
    val lastMessage: Message?,
    val unreadCount: Int,
    val timestamp: Long,
    val pinnedMessageIds: List<String>,
    val typingUsers: List<String>
)
```

---

## 🔥 Firebase Structure

### Message Document
```javascript
{
  id: "msg123",
  conversationId: "conv456",
  senderId: "user1",
  receiverId: "user2",
  content: "Hello!",
  timestamp: Timestamp,
  isRead: false,
  imageUrl: "",
  isEncrypted: false,
  status: "SENT",
  
  // Advanced features
  reactions: {
    "❤️": ["user3", "user4"],
    "👍": ["user1"]
  },
  replyToMessageId: "msg122",
  isEdited: true,
  editedAt: Timestamp,
  isDeleted: false,
  deletedFor: ["user5"]
}
```

### Conversation Document
```javascript
{
  id: "conv456",
  participantIds: ["user1", "user2"],
  lastMessage: "Hello!",
  lastMessageTimestamp: Timestamp,
  unreadCount: {
    "user1": 0,
    "user2": 3
  },
  
  // Advanced features
  pinnedMessageIds: ["msg120", "msg115"],
  typingUsers: ["user1"]
}
```

---

## 🎨 State Management

### Required State Variables
```kotlin
var selectedMessage by remember { mutableStateOf<Message?>(null) }
var showMessageMenu by remember { mutableStateOf(false) }
var replyToMessage by remember { mutableStateOf<Message?>(null) }
var editingMessage by remember { mutableStateOf<Message?>(null) }
var showSearch by remember { mutableStateOf(false) }
var searchQuery by remember { mutableStateOf("") }
var showDeleteDialog by remember { mutableStateOf(false) }
var showEmojiPicker by remember { mutableStateOf(false) }
var showOptionsMenu by remember { mutableStateOf(false) }
var showBlockDialog by remember { mutableStateOf(false) }
var isUserBlocked by remember { mutableStateOf(false) }
```

---

## ⚡ Common Operations

### Send Message with Reply
```kotlin
val optimisticMessage = Message(
    id = "temp_${System.currentTimeMillis()}",
    // ... other fields ...
    replyToMessageId = replyToMessage?.id
)
messages = messages + optimisticMessage

viewModel.sendMessage(conversationId, receiverId, content)
replyToMessage = null  // Clear reply
```

### Handle Long Press
```kotlin
MessageBubble(
    message = message,
    onLongPress = {
        selectedMessage = message
        showMessageMenu = true
    }
)
```

### Toggle Reaction
```kotlin
onReactionClick = { emoji ->
    if (message.reactions[emoji]?.contains(currentUserId) == true) {
        viewModel.removeReaction(message.id, emoji)
    } else {
        viewModel.addReaction(message.id, emoji)
    }
}
```

### Set Typing Indicator
```kotlin
PlantTextField(
    value = messageInput,
    onValueChange = { 
        messageInput = it
        viewModel.setTyping(conversationId, it.isNotBlank())
    }
)
```

---

## 🐛 Common Issues & Solutions

### Issue: Messages disappearing
**Solution:** Use `remember(conversationId)` for message list state

### Issue: Typing indicator not clearing
**Solution:** Call `setTyping(conversationId, false)` after send

### Issue: Reactions not updating
**Solution:** Ensure reactions map is properly parsed from Firebase

### Issue: Pinned messages not scrolling
**Solution:** Use `listState.animateScrollToItem(index)`

### Issue: Edit not showing "edited" label
**Solution:** Check `isEdited` field is true and not deleted

---

## 📊 Performance Tips

1. **Lazy Loading** - Use LazyColumn for message lists
2. **State Keys** - Use proper keys in LaunchedEffect
3. **Optimistic Updates** - Add message immediately, confirm later
4. **Cached Data** - Remember messages across recompositions
5. **Efficient Queries** - Use whereEqualTo for filtering
6. **Cleanup Listeners** - Use awaitClose in callbackFlow

---

## ✅ Testing Checklist

- [ ] Long-press shows all actions
- [ ] Each action works as expected
- [ ] Real-time updates appear
- [ ] Typing indicator shows/hides
- [ ] Block/unblock works
- [ ] Search filters correctly
- [ ] Pin/unpin updates banner
- [ ] Edit shows label
- [ ] Delete options work
- [ ] Reply preview appears
- [ ] Reactions toggle properly
- [ ] Copy to clipboard works

---

## 📞 Support

**Documentation:**
- `ADVANCED_CHAT_FEATURES_SUMMARY.md` - Full feature guide
- `CHAT_FEATURES_IMPLEMENTATION_COMPLETE.md` - Complete reference

**Code Locations:**
- Models: `data/model/`
- Repositories: `data/repository/`
- ViewModels: `ui/viewmodel/`
- UI: `ui/screens/messages/`
- Components: `ui/screens/messages/ChatFeatures.kt`

---

**Last Updated:** December 7, 2025  
**Version:** 1.0.0  
**Status:** ✅ Production Ready
