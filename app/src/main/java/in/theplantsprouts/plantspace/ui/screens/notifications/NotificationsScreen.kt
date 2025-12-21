package `in`.theplantsprouts.plantspace.ui.screens.notifications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubble
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import `in`.theplantsprouts.plantspace.data.model.Notification
import `in`.theplantsprouts.plantspace.data.model.NotificationType
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Composable
fun NotificationsScreen(
    navController: NavController,
    notificationViewModel: NotificationViewModel = viewModel()
) {
    val newNotifications by notificationViewModel.newNotifications.collectAsState()
    val earlierNotifications by notificationViewModel.earlierNotifications.collectAsState()
    
    // Refresh notifications on enter
    LaunchedEffect(Unit) {
        notificationViewModel.loadNotifications()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 80.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // New Section
                if (newNotifications.isNotEmpty()) {
                    item {
                        SectionHeader(title = "New", isNew = true)
                    }
                    items(newNotifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onClick = {
                                handleNotificationClick(navController, notificationViewModel, notification)
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // Earlier Section
                if (earlierNotifications.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Earlier", isNew = false)
                    }
                    items(earlierNotifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onClick = {
                                handleNotificationClick(navController, notificationViewModel, notification)
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // Empty State
                if (newNotifications.isEmpty() && earlierNotifications.isEmpty()) {
                    item {
                        EmptyState()
                    }
                } else {
                    // End of list message
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications, // Using Notifications icon as placeholder for potted_plant
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "You're all caught up!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Floating Top Bar
            FloatingTopBar(
                onBackClick = { navController.popBackStack() },
                onSettingsClick = { /* Navigate to settings if needed */ }
            )
        }
    }
}

@Composable
fun FloatingTopBar(
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            .height(64.dp) // Height to accommodate the floating pill
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .align(Alignment.TopCenter)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(50),
                    spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                ),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Button
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Transparent)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Title Capsule
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(32.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = "NOTIFICATIONS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Settings Button
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Transparent)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, isNew: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(bottom = 12.dp, start = 8.dp)
    ) {
        if (isNew) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            ),
            color = if (isNew) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NotificationItem(
    notification: Notification,
    onClick: () -> Unit
) {
    val containerColor = when (notification.type) {
        NotificationType.COMMENT -> MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
        else -> MaterialTheme.colorScheme.surface
    }
    
    val borderColor = when (notification.type) {
        NotificationType.COMMENT -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        else -> Color.Transparent
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Avatar with Badge
            Box(modifier = Modifier.padding(top = 4.dp)) {
                AsyncImage(
                    model = if (!notification.user.profileImageUrl.isNullOrEmpty()) notification.user.profileImageUrl else "https://ui-avatars.com/api/?name=${notification.user.fullName}&background=random",
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop
                )
                
                // Badge
                val (badgeIcon, badgeBg, badgeTint) = getBadgeStyle(notification.type)
                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 4.dp)
                        .size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildNotificationText(notification),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )

                // Extra content for comments
                if (notification.type == NotificationType.COMMENT) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"${notification.content}\"", // Assuming content holds the comment
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = getTimeAgo(notification.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Unread Indicator or Post Thumbnail
            if (!notification.isRead) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .align(Alignment.CenterVertically)
                )
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Notifications, // Placeholder
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No notifications yet",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "When you get notifications, they'll show up here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
        )
    }
}

fun getBadgeStyle(type: NotificationType): Triple<ImageVector, Color, Color> {
    return when (type) {
        NotificationType.FOLLOW -> Triple(
            Icons.Outlined.PersonAdd,
            Color(0xFFE3F2FD), // Blue 100
            Color(0xFF1E88E5)  // Blue 600
        )
        NotificationType.LIKE -> Triple(
            Icons.Outlined.Favorite,
            Color(0xFFFCE4EC), // Pink 100
            Color(0xFFE91E63)  // Pink 500
        )
        NotificationType.COMMENT -> Triple(
            Icons.Outlined.ChatBubble,
            Color(0xFFE8F5E9), // Green 100
            Color(0xFF43A047)  // Green 600
        )
        NotificationType.MENTION -> Triple(
            Icons.Default.AlternateEmail, // Using default as outlined might not exist for @
            Color(0xFFF3E5F5), // Purple 100
            Color(0xFF8E24AA)  // Purple 600
        )
        NotificationType.SYSTEM -> Triple(
            Icons.Default.Notifications,
            Color(0xFFFFFDE7), // Yellow 100
            Color(0xFFFBC02D)  // Yellow 700
        )
        else -> Triple(
            Icons.Default.Notifications,
            Color(0xFFF5F5F5),
            Color(0xFF757575)
        )
    }
}

fun buildNotificationText(notification: Notification): androidx.compose.ui.text.AnnotatedString {
    return buildAnnotatedString {
        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
            append(notification.user.fullName)
        }
        append(" ")
        when (notification.type) {
            NotificationType.FOLLOW -> append("started following you.")
            NotificationType.LIKE -> append("liked your post.")
            NotificationType.COMMENT -> append("commented on your post.")
            NotificationType.MENTION -> append("mentioned you in a post.")
            NotificationType.SYSTEM -> append(notification.content) // System notifications might just be the content
            else -> append(notification.content)
        }
    }
}

private fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
        diff < TimeUnit.HOURS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toMinutes(diff)}m ago"
        diff < TimeUnit.DAYS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toHours(diff)}h ago"
        diff < TimeUnit.DAYS.toMillis(7) -> "${TimeUnit.MILLISECONDS.toDays(diff)}d ago"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun handleNotificationClick(
    navController: NavController,
    viewModel: NotificationViewModel,
    notification: Notification
) {
    if (!notification.isRead) {
        viewModel.markAsRead(notification.id)
    }
    
    when (notification.type) {
        NotificationType.FOLLOW -> {
            navController.navigate(Screen.Profile.createRoute(notification.user.id))
        }
        NotificationType.LIKE,
        NotificationType.COMMENT,
        NotificationType.MENTION -> {
            notification.postId?.let { postId ->
                navController.navigate(Screen.PostDetail.createRoute(postId))
            }
        }
        NotificationType.MESSAGE -> {
            navController.navigate(Screen.Messages.route)
        }
        else -> {}
    }
}
