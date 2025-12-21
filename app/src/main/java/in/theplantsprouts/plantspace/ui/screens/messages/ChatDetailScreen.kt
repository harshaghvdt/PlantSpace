package `in`.theplantsprouts.plantspace.ui.screens.messages

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.model.Conversation
import `in`.theplantsprouts.plantspace.data.model.Message
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatDetailScreen(
    navController: NavController,
    conversationId: String,
    chatViewModel: ChatViewModel = viewModel()
) {
    val viewModel = chatViewModel
    val messagesState by viewModel.messages.collectAsState()
    val currentUserId = FirebaseConfig.currentUserId ?: "0"
    
    
    // Derived messages list from ViewModel state
    val messages = (messagesState as? Result.Success)?.data ?: emptyList()

    
    // Advanced features state
    var selectedMessage by remember { mutableStateOf<Message?>(null) }
    var showMessageMenu by remember { mutableStateOf(false) }
    var replyToMessage by remember { mutableStateOf<Message?>(null) }
    var editingMessage by remember { mutableStateOf<Message?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showPinnedMessagesDialog by remember { mutableStateOf(false) }
    var showStarredMessagesDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var isUserBlocked by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val currentConversationState by viewModel.currentConversation.collectAsState()
    
    val conversation = when (currentConversationState) {
        is Result.Success -> (currentConversationState as Result.Success<Conversation>).data
        else -> null
    }
    
    val otherUser = conversation?.participants?.firstOrNull()
    
    // Check if user is blocked
    LaunchedEffect(otherUser?.id) {
        otherUser?.id?.let { userId ->
            viewModel.isUserBlocked(userId) { blocked ->
                isUserBlocked = blocked
            }
        }
    }
    
    // Load messages
    LaunchedEffect(conversationId) {
        viewModel.loadMessages(conversationId)
    }
    

    
    var messageInput by remember { mutableStateOf("") }
    val sendMessageState by viewModel.sendMessageState.collectAsState()
    val listState = rememberLazyListState()
    
    // Auto-scroll
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            if (listState.firstVisibleItemIndex < 5) {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }
    
    // Pagination
    val shouldLoadMore = remember {
        derivedStateOf {
            val firstVisibleItemIndex = listState.firstVisibleItemIndex
            firstVisibleItemIndex < 5 && messages.isNotEmpty()
        }
    }
    
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            viewModel.loadMoreMessages()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Background Blobs
        val primaryColor = MaterialTheme.colorScheme.primary
        val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer
        val tertiaryContainerColor = MaterialTheme.colorScheme.tertiaryContainer
        
        Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.6f }) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = primaryColor.copy(alpha = 0.1f),
                    radius = 500f,
                    center = androidx.compose.ui.geometry.Offset(-100f, -100f),
                    blendMode = BlendMode.SrcOver // Multiply doesn't work well in dark mode sometimes
                )
                drawCircle(
                    color = secondaryContainerColor.copy(alpha = 0.2f),
                    radius = 400f,
                    center = androidx.compose.ui.geometry.Offset(size.width + 100f, size.height + 100f),
                    blendMode = BlendMode.SrcOver
                )
            }
            // Animated blob
            val infiniteTransition = rememberInfiniteTransition(label = "blob")
            val offset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 20f,
                animationSpec = infiniteRepeatable(
                    animation = tween(10000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "blobOffset"
            )
            
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = 100.dp, y = (-100).dp)
                    .size(300.dp)
                    .graphicsLayer {
                        translationX = offset
                        translationY = offset
                    }
                    .blur(60.dp)
                    .background(tertiaryContainerColor.copy(alpha = 0.3f), CircleShape)
            )
        }

        // Main Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.statusBars.asPaddingValues())
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
        ) {
            // Custom Header
            ChatHeader(
                otherUser = otherUser,
                conversationState = currentConversationState,
                onBackClick = { navController.navigateUp() },
                onProfileClick = { otherUser?.let { navController.navigate(Screen.Profile.createRoute(it.id)) } },
                onSearchClick = { showSearch = !showSearch },
                onPinClick = { showPinnedMessagesDialog = true },
                onStarClick = { showStarredMessagesDialog = true }
            )

            // Pinned messages banner
            val pinnedMessagesList = conversation?.pinnedMessageIds?.mapNotNull { pinnedId ->
                messages.find { it.id == pinnedId }
            } ?: emptyList()
            
            if (pinnedMessagesList.isNotEmpty()) {
                PinnedMessagesBanner(
                    pinnedMessages = pinnedMessagesList,
                    onMessageClick = { message ->
                        val index = messages.indexOf(message)
                        if (index >= 0) {
                            coroutineScope.launch { listState.animateScrollToItem(index) }
                        }
                    },
                    onUnpin = { message ->
                        viewModel.unpinMessage(conversationId, message.id)
                    }
                )
            }

            // Messages List
            Box(modifier = Modifier.weight(1f)) {
                if (currentConversationState is Result.Error) {
                    ErrorView(
                        message = (currentConversationState as Result.Error).exception.message ?: "Error loading messages",
                        onRetry = { viewModel.loadMessages(conversationId) }
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Date header
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(50),
                                    shadowElevation = 0.dp
                                ) {
                                    Text(
                                        text = "Today", // Ideally dynamic based on messages
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(messages) { message ->
                            val isFromCurrentUser = message.senderId == currentUserId
                            MessageBubble(
                                message = message,
                                isFromCurrentUser = isFromCurrentUser,
                                currentUserId = currentUserId,
                                onLongPress = {
                                    selectedMessage = message
                                    showMessageMenu = true
                                },
                                onReactionClick = { emoji ->
                                    if (message.reactions[emoji]?.contains(currentUserId) == true) {
                                        viewModel.removeReaction(message.id, emoji)
                                    } else {
                                        viewModel.addReaction(message.id, emoji)
                                    }
                                },
                                onSwipeToReply = { replyToMessage = message }
                            )
                        }
                    }
                }
                
                // Search Bar Overlay
                if (showSearch) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                            .padding(16.dp)
                    ) {
                        MessageSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            onClose = { 
                                showSearch = false
                                searchQuery = ""
                            }
                        )
                    }
                }
            }
        }

        // Bottom Input Area (Floating)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(WindowInsets.navigationBars.asPaddingValues())
                .padding(16.dp)
        ) {
            ChatInputArea(
                messageInput = messageInput,
                onValueChange = { 
                    messageInput = it
                    viewModel.setTyping(conversationId, it.isNotBlank())
                },
                onSend = {
                    if (messageInput.isNotBlank() && sendMessageState !is Result.Loading) {
                        val content = messageInput
                        val replyId = replyToMessage?.id
                        

                        
                        viewModel.sendMessage(conversationId, otherUser?.id ?: "", content)
                        
                        messageInput = ""
                        replyToMessage = null
                        viewModel.setTyping(conversationId, false)
                    }
                },
                replyToMessage = replyToMessage,
                onDismissReply = { replyToMessage = null },
                onSchedule = { showScheduleDialog = true }
            )
        }
    }

    // Dialogs
    if (showMessageMenu && selectedMessage != null) {
        MessageActionsDialog(
            message = selectedMessage!!,
            isFromCurrentUser = selectedMessage!!.senderId == currentUserId,
            onDismiss = { showMessageMenu = false },
            onCopy = {
                clipboardManager.setText(AnnotatedString(selectedMessage!!.content))
            },
            onReply = { replyToMessage = selectedMessage },
            onEdit = { 
                // Check if message is within 1 hour
                if (System.currentTimeMillis() - selectedMessage!!.timestamp < 3600000) {
                    editingMessage = selectedMessage
                } else {
                    android.widget.Toast.makeText(context, "Cannot edit message older than 1 hour", android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            onDelete = { showDeleteDialog = true },
            onReact = { showEmojiPicker = true },
            onPin = { viewModel.pinMessage(conversationId, selectedMessage!!.id) },
            onStar = {
                if (selectedMessage!!.starredBy.contains(currentUserId)) {
                    viewModel.unstarMessage(selectedMessage!!.id)
                } else {
                    viewModel.starMessage(selectedMessage!!.id)
                }
            },
            onReport = { showReportDialog = true },
            onForward = { /* TODO */ }
        )
    }
    
    if (showDeleteDialog && selectedMessage != null) {
        DeleteConfirmationDialog(
            isFromCurrentUser = selectedMessage!!.senderId == currentUserId,
            onDismiss = { showDeleteDialog = false },
            onDeleteForMe = {
                viewModel.deleteMessage(selectedMessage!!.id, false)
                selectedMessage = null
            },
            onDeleteForEveryone = {
                viewModel.deleteMessage(selectedMessage!!.id, true)
                selectedMessage = null
            }
        )
    }
    
    if (editingMessage != null) {
        EditMessageDialog(
            message = editingMessage!!,
            onDismiss = { editingMessage = null },
            onSave = { newContent ->
                viewModel.editMessage(editingMessage!!.id, newContent)
                editingMessage = null
            }
        )
    }
    
    if (showEmojiPicker && selectedMessage != null) {
        EmojiPickerDialog(
            onDismiss = { showEmojiPicker = false },
            onEmojiSelected = { emoji: String ->
                viewModel.addReaction(selectedMessage!!.id, emoji)
                selectedMessage = null
            }
        )
    }
    
    if (showPinnedMessagesDialog) {
        val pinnedMessagesList = conversation?.pinnedMessageIds?.mapNotNull { pinnedId ->
            messages.find { it.id == pinnedId }
        } ?: emptyList()
        
        PinnedMessagesDialog(
            pinnedMessages = pinnedMessagesList,
            onDismiss = { showPinnedMessagesDialog = false },
            onMessageClick = { message ->
                val index = messages.indexOf(message)
                if (index >= 0) {
                    coroutineScope.launch { listState.animateScrollToItem(index) }
                }
            },
            onUnpin = { message -> viewModel.unpinMessage(conversationId, message.id) }
        )
    }
    
    if (showStarredMessagesDialog) {
        val starredMessagesList = messages.filter { it.starredBy.contains(currentUserId) }
        StarredMessagesDialog(
            starredMessages = starredMessagesList,
            onDismiss = { showStarredMessagesDialog = false },
            onMessageClick = { message ->
                val index = messages.indexOf(message)
                if (index >= 0) {
                    coroutineScope.launch { listState.animateScrollToItem(index) }
                }
            },
            onUnstar = { message -> viewModel.unstarMessage(message.id) }
        )
    }
    
    if (showBlockDialog && otherUser != null) {
        BlockUserDialog(
            userName = otherUser.fullName,
            isBlocked = isUserBlocked,
            onDismiss = { showBlockDialog = false },
            onConfirm = {
                if (isUserBlocked) {
                    viewModel.unblockUser(otherUser.id) { if (it) isUserBlocked = false }
                } else {
                    viewModel.blockUser(otherUser.id) { 
                        if (it) {
                            isUserBlocked = true
                            navController.navigateUp()
                        }
                    }
                }
            }
        )
    }

    if (showReportDialog && selectedMessage != null) {
        ReportMessageDialog(
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, description ->
                viewModel.reportMessage(selectedMessage!!.id, reason, description) { success ->
                    if (success) {
                        android.widget.Toast.makeText(context, "Report submitted", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        android.widget.Toast.makeText(context, "Failed to submit report", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
                selectedMessage = null // Close selection
            }
        )
    }
    
    if (showScheduleDialog) {
        ScheduleMessageDialog(
            onDismiss = { showScheduleDialog = false },
            onSchedule = { timestamp ->
                if (messageInput.isNotBlank()) {
                    viewModel.sendMessage(conversationId, otherUser?.id ?: "", messageInput, scheduledFor = timestamp)
                    messageInput = ""
                    viewModel.setTyping(conversationId, false)
                }
            }
        )
    }
}

@Composable
fun ChatHeader(
    otherUser: User?,
    conversationState: Result<Conversation>?,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSearchClick: () -> Unit,
    onPinClick: () -> Unit,
    onStarClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(48.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Back Button
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                }

                // Profile Info
                Row(
                    modifier = Modifier.clickable(onClick = onProfileClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Avatar with Gradient Border
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                ),
                                CircleShape
                            )
                            .padding(2.dp)
                    ) {
                        if (otherUser?.profileImageUrl?.isNotEmpty() == true) {
                            AsyncImage(
                                model = otherUser.profileImageUrl,
                                contentDescription = "Profile",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = otherUser?.fullName?.firstOrNull()?.toString() ?: "?",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        // Active Status Dot
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }

                    Column {
                        Text(
                            text = otherUser?.fullName ?: "Chat",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = if (otherUser != null) formatActiveStatus(otherUser.lastActive) else "Loading...",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            // Actions
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                HeaderActionButton(Icons.Default.Search, onSearchClick)
                HeaderActionButton(Icons.Default.PushPin, onPinClick)
                HeaderActionButton(Icons.Default.Star, onStarClick)
            }
        }
    }
}

@Composable
fun HeaderActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(40.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: Message,
    isFromCurrentUser: Boolean,
    currentUserId: String,
    onLongPress: () -> Unit,
    onReactionClick: (String) -> Unit,
    onSwipeToReply: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.StartToEnd) {
                onSwipeToReply()
                false
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = false,
        backgroundContent = {
            val color = MaterialTheme.colorScheme.surfaceVariant
            val alignment = Alignment.CenterStart
            val icon = Icons.Default.Reply

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                 if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                     Icon(
                         icon,
                         contentDescription = "Reply",
                         tint = MaterialTheme.colorScheme.onSurfaceVariant
                     )
                 }
            }
        },
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (isFromCurrentUser) Alignment.End else Alignment.Start
            ) {
                // Avatar for other user
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isFromCurrentUser) {
                        // Placeholder for avatar
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), CircleShape)
                        )
                    }
        
                    Column(horizontalAlignment = if (isFromCurrentUser) Alignment.End else Alignment.Start) {
                        Surface(
                            shape = if (isFromCurrentUser) 
                                RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
                            else 
                                RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp),
                            color = if (isFromCurrentUser) {
                                 if (isSystemInDarkTheme()) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                 else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            } else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shadowElevation = 0.dp,
                            border = if (!isFromCurrentUser) BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)) else null,
                            modifier = Modifier
                                .widthIn(max = 300.dp)
                                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Text(
                                    text = if (message.isDeleted) "This message was deleted" else message.content,
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        lineHeight = 22.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    fontStyle = if (message.isDeleted) FontStyle.Italic else FontStyle.Normal
                                )
                                
                                // Metadata inside bubble
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = formatMessageTime(message.timestamp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        fontSize = 10.sp
                                    )
                                    if (isFromCurrentUser) {
                                        Icon(
                                            imageVector = Icons.Default.DoneAll,
                                            contentDescription = "Read",
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Reactions
                if (message.reactions.isNotEmpty()) {
                    ReactionsDisplay(message.reactions, currentUserId, onReactionClick)
                }
            }
        }
    )
}

@Composable
fun ChatInputArea(
    messageInput: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    replyToMessage: Message?,
    onDismissReply: () -> Unit,
    onSchedule: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (replyToMessage != null) {
            ReplyPreview(replyToMessage, onDismissReply)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Input Field Container
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(40.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { /* Attach */ }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.AttachFile, "Attach", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.rotate(45f))
                    }
                    
                    BasicTextField(
                        value = messageInput,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .height(40.dp), // Min height
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (messageInput.isEmpty()) {
                                    Text(
                                        text = "Plant a thought...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        fontSize = 16.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    
                    IconButton(onClick = { /* Emoji */ }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.SentimentSatisfied, "Emoji", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Send Button
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(56.dp)
                    .combinedClickable(
                        onClick = onSend,
                        onLongClick = onSchedule
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LocalFlorist,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.MoreVert, "Error", tint = MaterialTheme.colorScheme.error)
        Text(text = message, color = MaterialTheme.colorScheme.error)
        androidx.compose.material3.Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

// Helper functions
fun formatMessageTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
        else -> SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))
    }
}

fun formatActiveStatus(lastActive: Long): String {
    if (lastActive == 0L) return "Offline"
    
    val now = System.currentTimeMillis()
    val diff = now - lastActive
    
    return when {
        diff < 60000 -> "Active now"
        diff < 3600000 -> "Active ${diff / 60000}m ago"
        diff < 86400000 -> "Active ${diff / 3600000}h ago"
        else -> "Last seen ${SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(lastActive))}"
    }
}
