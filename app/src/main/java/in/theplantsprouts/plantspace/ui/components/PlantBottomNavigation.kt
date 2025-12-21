package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Floating Bottom Navigation Capsule
 * 
 * Layout:
 *         ┌──────────────────────┐
 *         │ 🔖  ➕ Sprout  🔔  ⚙️ │
 *         └──────────────────────┘
 */
@Composable
fun PlantBottomNavigation(
    items: List<NavigationItem>,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    isVisible: Boolean = true
) {
    // Legacy support - convert old function signature
    PlantBottomNavigationLegacy(
        onBookmarksClick = { onItemSelected("bookmarks") },
        onCreatePostClick = { onItemSelected("create") },
        onNotificationsClick = { onItemSelected("notifications") },
        onSettingsClick = { onItemSelected("settings") },
        currentRoute = selectedItem,
        notificationCount = items.find { it.route == "notifications" }?.badgeCount ?: 0,
        isVisible = isVisible,
        modifier = modifier
    )
}

/**
 * Legacy bottom navigation - kept for backward compatibility
 */
@Composable
private fun PlantBottomNavigationLegacy(
    onBookmarksClick: () -> Unit,
    onCreatePostClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentRoute: String = "",
    notificationCount: Int = 0,
    isVisible: Boolean = true
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(durationMillis = 300)
        ),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(durationMillis = 300)
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Background capsule with semi-transparent surface
            Surface(
                modifier = Modifier
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(32.dp),
                        clip = false
                    ),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bookmarks
                    IconButton(
                        onClick = onBookmarksClick,
                        modifier = Modifier
                            .size(48.dp)
                            .weight(1f)
                    ) {
                        Icon(
                            imageVector = if (currentRoute.contains("bookmarks")) 
                                Icons.Default.Bookmark 
                            else 
                                Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmarks",
                            modifier = Modifier.size(24.dp),
                            tint = if (currentRoute.contains("bookmarks"))
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    // Spacer for FAB - properly sized
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .weight(1.2f)
                    )
                    
                    // Notifications
                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (currentRoute.contains("notifications"))
                                    Icons.Default.Notifications
                                else
                                    Icons.Default.NotificationsNone,
                                contentDescription = "Notifications",
                                modifier = Modifier.size(24.dp),
                                tint = if (currentRoute.contains("notifications"))
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Notification badge
                        if (notificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 4.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.Text(
                                    text = if (notificationCount > 9) "9+" else notificationCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onError,
                                    fontSize = MaterialTheme.typography.labelSmall.fontSize * 0.7f
                                )
                            }
                        }
                    }
                    
                    // Settings
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .size(48.dp)
                            .weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            modifier = Modifier.size(24.dp),
                            tint = if (currentRoute.contains("settings"))
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Floating Action Button (Create Post) - Centered and elevated
            val fabElevation by animateDpAsState(
                targetValue = if (currentRoute.contains("create")) 8.dp else 16.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "fab_elevation"
            )
            
            FloatingActionButton(
                onClick = onCreatePostClick,
                modifier = Modifier
                    .offset(y = (-10).dp)
                    .size(64.dp)
                    .shadow(
                        elevation = fabElevation,
                        shape = CircleShape
                    ),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Sprout",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
