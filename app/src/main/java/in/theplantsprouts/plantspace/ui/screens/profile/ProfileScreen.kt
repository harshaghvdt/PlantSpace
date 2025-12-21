package `in`.theplantsprouts.plantspace.ui.screens.profile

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.model.Post
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.ui.components.MainScaffold
import `in`.theplantsprouts.plantspace.ui.components.PlantButton
import `in`.theplantsprouts.plantspace.ui.components.PlantOutlinedButton
import `in`.theplantsprouts.plantspace.ui.components.UniversalBottomCapsule
import `in`.theplantsprouts.plantspace.ui.components.UniversalTopBar
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.AuthViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.ChatViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.PostViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.UserViewModel

/**
 * Profile Screen - Display user information, stats, and posts
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    userId: String,
    authViewModel: AuthViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel(),
    postViewModel: PostViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel(),
    showNavigation: Boolean = true
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userProfileState by userViewModel.userProfile.collectAsState()
    val isFollowingState by userViewModel.isFollowing.collectAsState()
    val isCurrentUser = userId == "me" || userId == currentUser?.id
    val context = androidx.compose.ui.platform.LocalContext.current
    
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // Load user profile and posts when screen opens
    LaunchedEffect(userId, currentUser?.id) {
        val targetUserId = if (isCurrentUser) currentUser?.id else userId
        if (targetUserId != null && targetUserId != "me") {
            if (!isCurrentUser) {
                userViewModel.loadUserProfile(targetUserId)
            }
            postViewModel.loadUserPosts(targetUserId)
            postViewModel.loadLikedPosts(targetUserId)
        }
    }
    
    val userPostsResult by postViewModel.userPosts.collectAsState()
    val likedPostsResult by postViewModel.likedPosts.collectAsState()
    
    val userPosts = (userPostsResult as? Result.Success)?.data ?: emptyList()
    val likedPosts = (likedPostsResult as? Result.Success)?.data ?: emptyList()
    
    val userPostsError = (userPostsResult as? Result.Error)?.exception?.message
    
    // Debug logging for posts
    LaunchedEffect(userPosts, likedPosts) {
        println("ProfileScreen: User posts updated. Count: ${userPosts.size}")
        println("ProfileScreen: Liked posts updated. Count: ${likedPosts.size}")
    }
    
    // Determine which user to display
    val user: User? = when {
        isCurrentUser -> currentUser
        userProfileState is Result.Success -> (userProfileState as Result.Success<User>).data
        else -> null
    }

    // Filter posts based on selected tab (only for current user)
    val displayedPosts = remember(userPosts, likedPosts, selectedTab, isCurrentUser) {
        if (isCurrentUser) {
            when (selectedTab) {
                0 -> userPosts // Sprouts: All posts
                1 -> likedPosts // Watered: Liked posts
                2 -> userPosts.filter { it.imageUrls.isNotEmpty() } // Media: Posts with images
                else -> emptyList()
            }
        } else {
            // For other users, always show all their posts
            userPosts
        }
    }
    
    val isLoading = userProfileState is Result.Loading && !isCurrentUser
    val isPostsLoading = userPostsResult is Result.Loading
    
    // Use Box with Universal components for current user, regular Scaffold for other users
    if (isCurrentUser) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            ProfileContent(
                user = user,
                isLoading = isLoading,
                isPostsLoading = isPostsLoading,
                isCurrentUser = isCurrentUser,
                isFollowing = isFollowingState,
                selectedTab = selectedTab,
                userPosts = displayedPosts,
                postsError = if (selectedTab == 0) userPostsError else null,
                paddingValues = PaddingValues(top = 140.dp, bottom = 100.dp), // Space for top bar and bottom capsule
                context = context,
                navController = navController,
                onSelectedTabChange = { selectedTab = it },
                onEditProfileClick = { navController.navigate(Screen.EditProfile.route) },
                onFollowClick = {
                    user?.let { userViewModel.toggleFollow(it.id) }
                },
                onPostClick = { postId ->
                    navController.navigate(Screen.PostDetail.createRoute(postId))
                },
                onMessageClick = { targetUserId ->
                    chatViewModel.getOrCreateConversation(targetUserId) { conversationId ->
                        if (conversationId != null) {
                            navController.navigate(Screen.ChatDetail.createRoute(conversationId))
                        }
                    }
                },
                onFollowerClick = {
                    println("ProfileScreen: Follower click (Main). User: ${user?.id}")
                    user?.let { navController.navigate(Screen.UserList.createRoute(it.id, "followers")) }
                },
                onFollowingClick = {
                    println("ProfileScreen: Following click (Main). User: ${user?.id}")
                    user?.let { navController.navigate(Screen.UserList.createRoute(it.id, "following")) }
                }
            )

            // Universal Top Bar
            if (showNavigation) {
                UniversalTopBar(
                    currentRoute = Screen.CurrentUserProfile.route,
                    onNavigate = { route ->
                        if (route != Screen.CurrentUserProfile.route) {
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
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(user?.username ?: "Profile") },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { /* Show menu */ }) {
                            Icon(Icons.Default.MoreVert, "More options")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { paddingValues ->
            ProfileContent(
                user = user,
                isLoading = isLoading,
                isPostsLoading = isPostsLoading,
                isCurrentUser = isCurrentUser,
                isFollowing = isFollowingState,
                selectedTab = selectedTab,
                userPosts = displayedPosts,
                postsError = if (selectedTab == 0) userPostsError else null,
                paddingValues = paddingValues,
                context = context,
                navController = navController,
                onSelectedTabChange = { selectedTab = it },
                onEditProfileClick = { navController.navigate(Screen.EditProfile.route) },
                onFollowClick = {
                    user?.let { userViewModel.toggleFollow(it.id) }
                },
                onPostClick = { postId ->
                    navController.navigate(Screen.PostDetail.createRoute(postId))
                },
                onMessageClick = { targetUserId ->
                    chatViewModel.getOrCreateConversation(targetUserId) { conversationId ->
                        if (conversationId != null) {
                            navController.navigate(Screen.ChatDetail.createRoute(conversationId))
                        }
                    }
                },
                onFollowerClick = {
                    println("ProfileScreen: Follower click (Scaffold). User: ${user?.id}")
                    user?.let { navController.navigate(Screen.UserList.createRoute(it.id, "followers")) }
                },
                onFollowingClick = {
                    println("ProfileScreen: Following click (Scaffold). User: ${user?.id}")
                    user?.let { navController.navigate(Screen.UserList.createRoute(it.id, "following")) }
                }
            )
        }
    }
}

/**
 * Profile content component - shared between MainScaffold and regular Scaffold
 */
@Composable
private fun ProfileContent(
    user: User?,
    isLoading: Boolean,
    isPostsLoading: Boolean,
    isCurrentUser: Boolean,
    isFollowing: Boolean,
    selectedTab: Int,
    userPosts: List<Post>,
    postsError: String? = null,
    paddingValues: PaddingValues,
    context: android.content.Context,
    navController: NavController,
    onSelectedTabChange: (Int) -> Unit,
    onEditProfileClick: () -> Unit,
    onFollowClick: () -> Unit,
    onPostClick: (String) -> Unit,
    onMessageClick: (String) -> Unit,
    onFollowerClick: () -> Unit,
    onFollowingClick: () -> Unit
) {
    when {
        isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        user == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "User not found",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding()),
                contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding() + 16.dp)
            ) {
            // Profile Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Stats and Avatar Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Left Stat: Followers
                        StatColumn(
                            label = "Followers",
                            count = user.followersCount ?: 0,
                            modifier = Modifier.clickable { onFollowerClick() }
                        )
                        
                        // Center Avatar (Larger)
                        Surface(
                            modifier = Modifier.size(120.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(4.dp, MaterialTheme.colorScheme.surface)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (!user.profileImageUrl.isNullOrBlank()) {
                                    coil.compose.AsyncImage(
                                        model = user.profileImageUrl,
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = user.fullName?.firstOrNull()?.toString()?.uppercase() ?: "?",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        
                        // Right Stat: Following
                        StatColumn(
                            label = "Following",
                            count = user.followingCount ?: 0,
                            modifier = Modifier.clickable { onFollowingClick() }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Full Name
                    if (!user.fullName.isNullOrBlank()) {
                        Text(
                            text = user.fullName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Username
                    Text(
                        text = "@${user.username ?: "unknown"}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    
                    // Bio (if present)
                    if (!user.bio.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = user.bio ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }

                    // Website (if present)
                    if (!user.website.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable {
                                // In a real app, open URL
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share, // Using Share icon as generic link icon for now
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = user.website,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    
                    // Location and Join Date
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!user.location.isNullOrEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = user.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        // Join Date
                        val joinDate = java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(user.joinDate))
                        Text(
                            text = "Joined $joinDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // PlantZone Badge Section
                    if (!user.plantZoneBadge.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "🌿",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = user.plantZoneBadge,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    
                    // Gardening Profile Section
                    if (user.experienceLevel.isNotEmpty() || user.gardenType.isNotEmpty() || user.gardeningStyle.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(horizontal = 32.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (user.experienceLevel.isNotEmpty()) {
                                ProfileBadge(label = "Level", value = user.experienceLevel)
                            }
                            if (user.gardenType.isNotEmpty()) {
                                ProfileBadge(label = "Garden", value = user.gardenType)
                            }
                            if (user.gardeningStyle.isNotEmpty()) {
                                ProfileBadge(label = "Style", value = user.gardeningStyle)
                            }
                        }
                    }

                    // Purpose Section
                    if (user.purpose.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Here to",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            user.purpose.forEach { purposeItem ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = purposeItem,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    // Interests Section
                    if (user.interests.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Interests",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            user.interests.forEach { interest ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = interest,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    // Plants Grown Section
                    if (user.plantsGrown.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "🌱 Growing",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            user.plantsGrown.forEach { plant ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = plant,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    // Plants Liked Section
                    if (user.plantsLiked.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "💚 Want to Grow",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            user.plantsLiked.forEach { plant ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = plant,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    // Social Links Section
                    if (user.socialLinks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Connect",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            user.socialLinks.forEach { (platform, link) ->
                                if (link.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.clickable {
                                            // In a real app, open the link
                                        }
                                    ) {
                                        Text(
                                            text = when (platform.lowercase()) {
                                                "instagram" -> "📷"
                                                "youtube" -> "📹"
                                                else -> "🔗"
                                            },
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = platform.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = link,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Action Buttons Row
                    if (isCurrentUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Edit Profile Button
                            PlantOutlinedButton(
                                text = "✏️ Edit Profile",
                                onClick = onEditProfileClick,
                                modifier = Modifier.weight(1f)
                            )
                            
                            // Share Profile Button
                            PlantOutlinedButton(
                                text = "🔗 Share",
                                onClick = {
                                    val shareText = "Check out @${user.username}'s garden on PlantSpace!"
                                    val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            
                            // Settings Icon Button
                            androidx.compose.material3.FilledTonalIconButton(
                                onClick = { navController.navigate(Screen.Settings.route) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings"
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isFollowing) {
                                PlantOutlinedButton(
                                    text = "Unfollow",
                                    onClick = onFollowClick,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                PlantButton(
                                    text = "Follow",
                                    onClick = onFollowClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            
                            PlantOutlinedButton(
                                text = "Message",
                                onClick = {
                                    user?.let { targetUser ->
                                        onMessageClick(targetUser.id)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            
            // Tabs (only for current user)
            if (isCurrentUser) {
                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { onSelectedTabChange(0) },
                            text = { Text("Sprouts (${user.postsCount ?: 0})") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { onSelectedTabChange(1) },
                            text = { Text("Watered") }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { onSelectedTabChange(2) },
                            text = { Text("Media") }
                        )
                    }
                }
            }
            
            // Content based on selected tab
            item {
                when {
                    postsError != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Error loading posts: $postsError",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    isPostsLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    userPosts.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val emptyText = if (isCurrentUser) {
                                when (selectedTab) {
                                    0 -> "🌱\n\nNo sprouts yet"
                                    1 -> "💧\n\nNo watered sprouts yet"
                                    2 -> "📸\n\nNo media yet"
                                    else -> ""
                                }
                            } else {
                                "🌱\n\nNo posts yet"
                            }
                            Text(
                                text = emptyText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    else -> {
                        PostsGrid(
                            posts = userPosts,
                            onPostClick = onPostClick
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formatCount(count),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Posts grid with variable span - images in 1x1, text posts in 1x3
 */
@Composable
private fun PostsGrid(
    posts: List<Post>,
    onPostClick: (String) -> Unit
) {
    // Process posts into rows - memoized to avoid reprocessing on every recomposition
    val rows = remember(posts) {
        buildPostRows(posts)
    }
    
    Column(modifier = Modifier.padding(16.dp)) {
        rows.forEachIndexed { index, row ->
            when (row) {
                is PostRow.TextPost -> {
                    TextPostItem(
                        post = row.post,
                        onClick = { onPostClick(row.post.id) }
                    )
                }
                is PostRow.ImagePostsRow -> {
                    ImagePostsRow(
                        posts = row.posts,
                        onPostClick = onPostClick,
                        key = "row_$index"
                    )
                }
            }
            if (index < rows.size - 1) {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

/**
 * Sealed class to represent different row types
 */
private sealed class PostRow {
    data class TextPost(val post: Post) : PostRow()
    data class ImagePostsRow(val posts: List<Post>) : PostRow()
}

/**
 * Build rows from posts list - images grouped in rows of 3, text posts take full width
 */
private fun buildPostRows(posts: List<Post>): List<PostRow> {
    val rows = mutableListOf<PostRow>()
    var currentImageRow = mutableListOf<Post>()
    
    posts.forEach { post ->
        if (post.imageUrls.isEmpty()) {
            // Text post - flush current image row if any, then add text post
            if (currentImageRow.isNotEmpty()) {
                rows.add(PostRow.ImagePostsRow(currentImageRow.toList()))
                currentImageRow.clear()
            }
            rows.add(PostRow.TextPost(post))
        } else {
            // Image post - add to current row
            currentImageRow.add(post)
            if (currentImageRow.size == 3) {
                rows.add(PostRow.ImagePostsRow(currentImageRow.toList()))
                currentImageRow.clear()
            }
        }
    }
    
    // Add remaining image posts
    if (currentImageRow.isNotEmpty()) {
        rows.add(PostRow.ImagePostsRow(currentImageRow.toList()))
    }
    
    return rows
}

/**
 * Row of image posts (up to 3 posts in 1x1 grid cells)
 */
@Composable
private fun ImagePostsRow(
    posts: List<Post>,
    onPostClick: (String) -> Unit,
    key: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        posts.forEach { post ->
            ImagePostItem(
                post = post,
                onClick = { onPostClick(post.id) },
                modifier = Modifier.weight(1f)
            )
        }
        // Fill remaining space if less than 3 items
        repeat(3 - posts.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/**
 * Image post item - 1x1 aspect ratio
 */
@Composable
private fun ImagePostItem(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            coil.compose.AsyncImage(
                model = post.imageUrls.firstOrNull(),
                contentDescription = "Post Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            
            // Likes badge overlay
            if (post.likes > 0) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "💧",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = formatCount(post.likes),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * Text post item - spans full width (1x3)
 */
@Composable
private fun TextPostItem(
    post: Post,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            
            if (post.likes > 0 || post.comments > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (post.likes > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "💧",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = formatCount(post.likes),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (post.comments > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "💬",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = formatCount(post.comments),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 1000000 -> "${count / 1000000}M"
        count >= 1000 -> "${count / 1000}K"
        else -> count.toString()
    }
}
