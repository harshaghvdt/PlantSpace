package `in`.theplantsprouts.plantspace.ui.screens.messages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.zIndex
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.model.Conversation
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.ui.components.MainScaffold
import `in`.theplantsprouts.plantspace.ui.components.UniversalBottomCapsule
import `in`.theplantsprouts.plantspace.ui.components.UniversalTopBar
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.ChatViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.UserViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Messages Screen - List of conversations
 * Revamped UI to match "PlantSpace Messages List" design
 */
@Composable
fun MessagesScreen(
    navController: NavController,
    chatViewModel: ChatViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel(),
    showNavigation: Boolean = true
) {
    val viewModel = chatViewModel
    val conversationsState by viewModel.conversations.collectAsState()
    val userProfileState by userViewModel.userProfile.collectAsState()
    
    val currentUserId = FirebaseConfig.currentUserId
    
    LaunchedEffect(currentUserId) {
        if (currentUserId != null) {
            userViewModel.loadUserProfile(currentUserId)
        }
    }
    
    val currentUser = when (userProfileState) {
        is Result.Success -> (userProfileState as Result.Success<User>).data
        else -> null
    }
    
    // Get unique folders from user profile + "All"
    val folders = remember(currentUser) {
        val userFolders = currentUser?.chatFolders?.values?.distinct()?.sorted() ?: emptyList()
        listOf("All") + userFolders
    }
    
    var selectedFolderIndex by remember { mutableStateOf(0) }
    val selectedFolder = folders.getOrElse(selectedFolderIndex) { "All" }
    
    // Extract conversations from state - no mock data
    val conversations = when (conversationsState) {
        is Result.Success -> (conversationsState as Result.Success<List<Conversation>>).data
        is Result.Error -> emptyList() // Show empty state on error
        Result.Loading -> emptyList()
    }
    
    val searchQuery = remember { mutableStateOf("") }
    var showSettingsMenu by remember { mutableStateOf(false) }
    var showFoldersSettingsDialog by remember { mutableStateOf(false) }
    
    // Filter conversations based on search query and folder
    val filteredConversations = remember(conversations, searchQuery.value, selectedFolder, currentUser) {
        var filtered = conversations
        
        // Filter by folder
        if (selectedFolder != "All" && currentUser != null) {
            filtered = filtered.filter { conversation ->
                currentUser.chatFolders[conversation.id] == selectedFolder
            }
        }
        
        // Filter by search query
        if (searchQuery.value.isNotEmpty()) {
            filtered = filtered.filter { conversation ->
                val otherUser = conversation.participants.firstOrNull()
                otherUser?.fullName?.contains(searchQuery.value, ignoreCase = true) == true ||
                otherUser?.username?.contains(searchQuery.value, ignoreCase = true) == true ||
                conversation.lastMessage?.content?.contains(searchQuery.value, ignoreCase = true) == true
            }
        }
        filtered
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 140.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search Bar and Edit Button Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Search Input
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(
                                elevation = 2.dp,
                                shape = RoundedCornerShape(50),
                                spotColor = Color.Black.copy(alpha = 0.05f)
                            )
                    ) {
                        OutlinedTextField(
                            value = searchQuery.value,
                            onValueChange = { searchQuery.value = it },
                            placeholder = {
                                Text(
                                    "Search active chats...",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                disabledContainerColor = MaterialTheme.colorScheme.surface,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }

                    // Edit/New Chat Button
                    Surface(
                        onClick = { navController.navigate(Screen.NewChat.route) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                                contentDescription = "New Chat",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
            
            // Folders Tabs
            if (folders.size > 1) {
                item {
                    ScrollableTabRow(
                        selectedTabIndex = selectedFolderIndex,
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        divider = {},
                        indicator = {}, // Hide default indicator for cleaner look
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        folders.forEachIndexed { index, folder ->
                            val isSelected = selectedFolderIndex == index
                            Surface(
                                onClick = { selectedFolderIndex = index },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(
                                    text = folder,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            if (filteredConversations.isEmpty()) {
                // Empty state
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.value.isEmpty()) 
                                "Start a new conversation with your plant buds! 🌿"
                            else 
                                "No chats found matching '${searchQuery.value}'",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredConversations) { conversation ->
                    ConversationCard(
                        conversation = conversation,
                        onClick = {
                            navController.navigate(
                                Screen.ChatDetail.createRoute(conversation.id)
                            )
                        },
                        onMoveToFolder = { folder ->
                            viewModel.setChatFolder(conversation.id, folder)
                        },
                        availableFolders = listOf("Personal", "Work", "Family", "Friends"),
                        currentFolder = currentUser?.chatFolders?.get(conversation.id)
                    )
                }
            }
        }
        
        // Universal Top Bar
        // Universal Top Bar
        if (showNavigation) {
            UniversalTopBar(
                currentRoute = Screen.Messages.route,
                onNavigate = { route ->
                    if (route != Screen.Messages.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier.align(Alignment.TopCenter).zIndex(1f)
            )
        }

        // Universal Bottom Capsule
        if (showNavigation) {
            UniversalBottomCapsule(
                onAddClick = {
                    navController.navigate(Screen.CreatePost.route)
                },
                onNotificationsClick = {
                    navController.navigate(Screen.Notifications.route)
                },
                onBookmarksClick = {
                    navController.navigate(Screen.Bookmarks.route)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
        
        // Chat Folders Settings Dialog
        if (showFoldersSettingsDialog) {
            ChatFoldersSettingsDialog(
                currentFolders = folders.filter { it != "All" },
                onDismiss = { showFoldersSettingsDialog = false },
                onCreateFolder = { folderName ->
                    android.widget.Toast.makeText(
                        navController.context,
                        "Folder '$folderName' will be created when you move a chat to it",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                },
                onDeleteFolder = { folderName ->
                    viewModel.removeAllChatsFromFolder(folderName)
                    android.widget.Toast.makeText(
                        navController.context,
                        "Folder '$folderName' deleted",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}

@Composable
private fun ConversationCard(
    conversation: Conversation,
    onClick: () -> Unit,
    onMoveToFolder: (String) -> Unit,
    availableFolders: List<String>,
    currentFolder: String?,
    modifier: Modifier = Modifier
) {
    val otherUser = conversation.participants.firstOrNull()
    var showMenu by remember { mutableStateOf(false) }
    var showFolderDialog by remember { mutableStateOf(false) }
    
    // Card Container
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(32.dp),
                spotColor = Color.Black.copy(alpha = 0.05f)
            ),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Handled by shadow modifier
    ) {
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top, // Align top to match design
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Avatar with Border
                Box(
                    modifier = Modifier.size(64.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp), // Space for border
                        shape = CircleShape,
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.primary else Color.Transparent
                        ),
                        color = Color.Transparent
                    ) {
                        if (otherUser?.profileImageUrl?.isNotEmpty() == true) {
                            AsyncImage(
                                model = otherUser.profileImageUrl,
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(
                                    text = otherUser?.fullName?.firstOrNull()?.toString()?.uppercase() ?: "?",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    
                    // Online Indicator (Optional, if data available)
                    // Box(
                    //     modifier = Modifier
                    //         .align(Alignment.BottomEnd)
                    //         .size(16.dp)
                    //         .background(Color.Green, CircleShape)
                    //         .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    // )
                }
                
                // Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp) // Slight adjustment for alignment
                ) {
                    // Name and Time Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = otherUser?.fullName ?: "Unknown",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        
                        Text(
                            text = getTimeAgo(conversation.timestamp),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Message Preview
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(
                                    topStart = 0.dp,
                                    topEnd = 16.dp,
                                    bottomEnd = 16.dp,
                                    bottomStart = 16.dp
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .fillMaxWidth() // Or wrap content depending on design preference
                    ) {
                        Text(
                            text = conversation.lastMessage?.content ?: "No messages",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            
            // Unread Dot (Absolute positioning if needed, or part of the layout)
            if (conversation.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 24.dp, end = 24.dp) // Adjust position
                        .size(12.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
            }
        }
    }
}

@Composable
fun FolderSelectionDialog(
    currentFolder: String?,
    availableFolders: List<String>,
    onDismiss: () -> Unit,
    onFolderSelected: (String) -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Move to Folder") },
        text = {
            Column {
                // Option to remove from folder (Move to All)
                if (currentFolder != null) {
                    ListItem(
                        headlineContent = { Text("Remove from folder") },
                        leadingContent = { Icon(androidx.compose.material.icons.Icons.Default.Close, null) },
                        modifier = Modifier.clickable { onFolderSelected("All") }
                    )
                    HorizontalDivider()
                }
                
                availableFolders.forEach { folder ->
                    ListItem(
                        headlineContent = { Text(folder) },
                        leadingContent = { 
                            if (currentFolder == folder) 
                                Icon(androidx.compose.material.icons.Icons.Default.Check, null)
                            else
                                Icon(androidx.compose.material.icons.Icons.Default.Folder, null)
                        },
                        modifier = Modifier.clickable { onFolderSelected(folder) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ChatFoldersSettingsDialog(
    currentFolders: List<String>,
    onDismiss: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onDeleteFolder: (String) -> Unit
) {
    var newFolderName by remember { mutableStateOf("") }
    var showCreateField by remember { mutableStateOf(false) }
    
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Chat Folders") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Organize your chats into folders",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Existing folders
                if (currentFolders.isEmpty()) {
                    Text(
                        text = "No folders yet. Create one to get started!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Text(
                        text = "Your Folders:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    currentFolders.forEach { folder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(text = folder)
                            }
                            IconButton(
                                onClick = { onDeleteFolder(folder) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                    contentDescription = "Delete folder",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Create new folder
                if (showCreateField) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it },
                            placeholder = { Text("Folder name") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                if (newFolderName.isNotBlank() && newFolderName != "All") {
                                    onCreateFolder(newFolderName)
                                    newFolderName = ""
                                    showCreateField = false
                                }
                            },
                            enabled = newFolderName.isNotBlank() && newFolderName != "All"
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Check,
                                contentDescription = "Create folder"
                            )
                        }
                        IconButton(
                            onClick = {
                                showCreateField = false
                                newFolderName = ""
                            }
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                contentDescription = "Cancel"
                            )
                        }
                    }
                } else {
                    TextButton(
                        onClick = { showCreateField = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create New Folder")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

private fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "now"
        diff < TimeUnit.MINUTES.toMillis(60) -> "${TimeUnit.MILLISECONDS.toMinutes(diff)}m"
        diff < TimeUnit.HOURS.toMillis(24) -> "${TimeUnit.MILLISECONDS.toHours(diff)}h"
        diff < TimeUnit.DAYS.toMillis(2) -> "Yesterday"
        diff < TimeUnit.DAYS.toMillis(7) -> "${TimeUnit.MILLISECONDS.toDays(diff)}d"
        else -> SimpleDateFormat("M/d", Locale.getDefault()).format(Date(timestamp))
    }
}
