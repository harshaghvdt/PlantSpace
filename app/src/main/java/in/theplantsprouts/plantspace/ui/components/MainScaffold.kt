package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import androidx.compose.runtime.remember

/**
 * Main Scaffold with premium navigation system
 * Features: Enhanced top bar + floating bottom-right capsule + gesture navigation
 */
@Composable
fun MainScaffold(
    navController: NavController,
    currentTab: String,
    currentRoute: String,
    unreadMessageCount: Int = 0,
    notificationCount: Int = 0,
    isBottomBarVisible: Boolean = true,
    enableGestureNavigation: Boolean = true,
    content: @Composable (PaddingValues) -> Unit
) {
    val tabOrder = remember { listOf("Home", "Explore", "Messages", "Profile") }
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
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Content with gesture navigation
            if (enableGestureNavigation) {
                GestureNavigationHandler(
                    currentTab = currentTab,
                    tabOrder = tabOrder,
                    onNavigateToTab = { targetTab ->
                        val targetRoute = when (targetTab) {
                            "Home" -> Screen.Home.route
                            "Explore" -> Screen.Explore.route
                            "Messages" -> Screen.Messages.route
                            "Profile" -> Screen.CurrentUserProfile.route
                            else -> null
                        }
                        targetRoute?.let { route ->
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    content(paddingValues)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    content(paddingValues)
                }
            }
            
            // Floating bottom-right capsule (replaces bottom navigation)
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
