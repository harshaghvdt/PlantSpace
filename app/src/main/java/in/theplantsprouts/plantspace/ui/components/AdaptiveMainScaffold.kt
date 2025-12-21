package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.navigation.Screen

/**
 * Adaptive Main Scaffold with Material 3 responsive navigation
 * 
 * Phone (Compact):    PlantTopAppBar + FloatingBottomCapsule
 * Tablet (Medium+):   NavigationRail + PlantTopAppBar + FloatingActionButton
 */
@Composable
fun AdaptiveMainScaffold(
    navController: NavController,
    currentTab: String,
    currentRoute: String,
    unreadMessageCount: Int = 0,
    notificationCount: Int = 0,
    isBottomBarVisible: Boolean = true,
    content: @Composable (PaddingValues) -> Unit
) {
    val useNavigationRail = shouldUseNavigationRail()
    
    // Define navigation items for main tabs
    val mainNavigationItems = remember {
        listOf(
            NavigationItem(
                route = Screen.Home.route,
                label = "Home",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home
            ),
            NavigationItem(
                route = Screen.Explore.route,
                label = "Explore",
                selectedIcon = Icons.Filled.Explore,
                unselectedIcon = Icons.Outlined.Explore
            ),
            NavigationItem(
                route = Screen.Messages.route,
                label = "Messages",
                selectedIcon = Icons.Filled.Message,
                unselectedIcon = Icons.Outlined.Message,
                badgeCount = if (unreadMessageCount > 0) unreadMessageCount else null,
                hasBadge = unreadMessageCount > 0
            ),
            NavigationItem(
                route = Screen.CurrentUserProfile.route,
                label = "Profile",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person
            )
        )
    }
    
    // Define secondary navigation items (bottom capsule actions)
    val secondaryNavigationItems = remember {
        listOf(
            NavigationItem(
                route = "bookmarks",
                label = "Bookmarks",
                selectedIcon = Icons.Filled.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder
            ),
            NavigationItem(
                route = "notifications",
                label = "Notifications",
                selectedIcon = Icons.Filled.Notifications,
                unselectedIcon = Icons.Outlined.NotificationsNone,
                badgeCount = if (notificationCount > 0) notificationCount else null,
                hasBadge = notificationCount > 0
            ),
            NavigationItem(
                route = "settings",
                label = "Settings",
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings
            )
        )
    }
    
    if (useNavigationRail) {
        // Tablet/Desktop Layout with NavigationRail
        Row(modifier = Modifier.fillMaxSize()) {
            // Main NavigationRail for primary tabs
            PlantNavigationRail(
                items = mainNavigationItems,
                selectedItem = currentTab,
                onItemSelected = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxHeight(),
                header = {
                    // App logo or title
                    Spacer(modifier = Modifier.height(16.dp))
                }
            )
            
            // Main content with top bar and FAB
            Scaffold(
                topBar = {
                    // Can add a simpler top bar for tablets if needed
                    PlantTopAppBar(
                        currentTab = currentTab,
                        onHomeClick = { navController.navigate(Screen.Home.route) },
                        onExploreClick = { navController.navigate(Screen.Explore.route) },
                        onMessagesClick = { navController.navigate(Screen.Messages.route) },
                        onProfileClick = { navController.navigate(Screen.CurrentUserProfile.route) },
                        unreadMessageCount = unreadMessageCount
                    )
                },
                floatingActionButton = {
                    // Extended FAB for create post on tablets
                    ExtendedFloatingActionButton(
                        onClick = { navController.navigate(Screen.CreatePost.route) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Create Sprout"
                            )
                        },
                        text = { Text("Create Sprout") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                },
                modifier = Modifier.weight(1f)
            ) { paddingValues ->
                content(paddingValues)
            }
            
            // Optional secondary rail for quick actions on very large screens
            if (isExpandedScreen()) {
                PlantNavigationRail(
                    items = secondaryNavigationItems,
                    selectedItem = currentRoute,
                    onItemSelected = { route ->
                        when (route) {
                            "bookmarks" -> navController.navigate(Screen.Bookmarks.route)
                            "notifications" -> navController.navigate(Screen.Notifications.route)
                            "settings" -> navController.navigate(Screen.Settings.route)
                        }
                    },
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    } else {
        // Phone Layout with Top Bar and Bottom Capsule
        Scaffold(
            topBar = {
                PlantTopAppBar(
                    currentTab = currentTab,
                    onHomeClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onExploreClick = {
                        navController.navigate(Screen.Explore.route) {
                            launchSingleTop = true
                        }
                    },
                    onMessagesClick = {
                        navController.navigate(Screen.Messages.route) {
                            launchSingleTop = true
                        }
                    },
                    onProfileClick = {
                        navController.navigate(Screen.CurrentUserProfile.route) {
                            launchSingleTop = true
                        }
                    },
                    unreadMessageCount = unreadMessageCount
                )
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Main content
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    content(paddingValues)
                }
                
                // Floating bottom capsule for secondary actions
                FloatingBottomCapsule(
                    onCreatePostClick = {
                        navController.navigate(Screen.CreatePost.route)
                    },
                    onNotificationsClick = {
                        navController.navigate(Screen.Notifications.route) {
                            launchSingleTop = true
                        }
                    },
                    onBookmarksClick = {
                        navController.navigate(Screen.Bookmarks.route) {
                            launchSingleTop = true
                        }
                    },
                    onSettingsClick = {
                        navController.navigate(Screen.Settings.route) {
                            launchSingleTop = true
                        }
                    },
                    currentRoute = currentRoute,
                    notificationCount = notificationCount,
                    isVisible = isBottomBarVisible
                )
            }
        }
    }
}
