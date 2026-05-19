package `in`.theplantsprouts.plantspace.ui.screens.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.components.UniversalBottomCapsule
import `in`.theplantsprouts.plantspace.ui.components.UniversalTopBar
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.screens.explore.ExploreScreen
import `in`.theplantsprouts.plantspace.ui.screens.home.HomeScreen
import `in`.theplantsprouts.plantspace.ui.screens.messages.MessagesScreen
import `in`.theplantsprouts.plantspace.ui.screens.profile.ProfileScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    navController: NavController,
    initialTab: Int = 0,
    chatViewModel: `in`.theplantsprouts.plantspace.ui.viewmodel.ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    notificationViewModel: `in`.theplantsprouts.plantspace.ui.viewmodel.NotificationViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val pagerState = rememberPagerState(initialPage = initialTab) { 4 }
    val scope = rememberCoroutineScope()

    val unreadMessagesCount by chatViewModel.totalUnreadMessages.collectAsState()
    val unreadNotificationsCount by notificationViewModel.unreadCount.collectAsState()

    // Sync pager state with initialTab if it changes (e.g. deep link)


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1 // Preload adjacent screens
        ) { page ->
            when (page) {
                0 -> HomeScreen(navController = navController, showNavigation = false)
                1 -> ExploreScreen(navController = navController, showNavigation = false)
                2 -> MessagesScreen(navController = navController, showNavigation = false)
                3 -> ProfileScreen(navController = navController, userId = "me", showNavigation = false)
            }
        }

        // Universal Top Bar
        // We need to map page index to route for the TopBar to highlight correctly
        val currentRoute = when (pagerState.currentPage) {
            0 -> Screen.Home.route
            1 -> Screen.Explore.route
            2 -> Screen.Messages.route
            3 -> Screen.CurrentUserProfile.route
            else -> Screen.Home.route
        }

        UniversalTopBar(
            currentRoute = currentRoute,
            onNavigate = { route ->
                val targetPage = when (route) {
                    "home" -> 0
                    "explore" -> 1
                    "messages" -> 2
                    "profile/me" -> 3
                    else -> 0
                }
                scope.launch {
                    pagerState.animateScrollToPage(targetPage)
                }
            },
            modifier = Modifier.align(Alignment.TopCenter),
            hasUnreadMessages = unreadMessagesCount > 0
        )

        // Universal Bottom Capsule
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
            onUptoNewClick = {
                navController.navigate(Screen.UptoNew.route)
            },
            modifier = Modifier.align(Alignment.BottomEnd),
            notificationCount = unreadNotificationsCount
        )
    }
}
