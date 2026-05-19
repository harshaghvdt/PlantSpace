package `in`.theplantsprouts.plantspace.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import `in`.theplantsprouts.plantspace.ui.screens.auth.EmailVerificationScreen
import `in`.theplantsprouts.plantspace.ui.screens.auth.ForgotPasswordScreen
import `in`.theplantsprouts.plantspace.ui.screens.auth.LoginScreen
import `in`.theplantsprouts.plantspace.ui.screens.auth.ProfileSetupScreen
import `in`.theplantsprouts.plantspace.ui.screens.auth.SignupScreen
import `in`.theplantsprouts.plantspace.ui.screens.auth.WelcomeScreen
import `in`.theplantsprouts.plantspace.ui.screens.bookmarks.BookmarksScreen
import `in`.theplantsprouts.plantspace.ui.screens.explore.ExploreScreen
import `in`.theplantsprouts.plantspace.ui.screens.home.HomeScreen
import `in`.theplantsprouts.plantspace.ui.screens.main.MainScreen
import `in`.theplantsprouts.plantspace.ui.screens.messages.ChatDetailScreen
import `in`.theplantsprouts.plantspace.ui.screens.messages.MessagesScreen
import `in`.theplantsprouts.plantspace.ui.screens.notifications.NotificationsScreen
import `in`.theplantsprouts.plantspace.ui.screens.post.AddLocationScreen
import `in`.theplantsprouts.plantspace.ui.screens.post.CreatePostScreen
import `in`.theplantsprouts.plantspace.ui.screens.post.PostDetailScreen
import `in`.theplantsprouts.plantspace.ui.screens.profile.EditProfileScreen
import `in`.theplantsprouts.plantspace.ui.screens.profile.ProfileScreen
import `in`.theplantsprouts.plantspace.ui.screens.search.SearchResultsScreen
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsScreen
import `in`.theplantsprouts.plantspace.ui.screens.analytics.AnalyticsDashboardScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.ChatViewModel
import androidx.compose.runtime.remember
import androidx.navigation.NavBackStackEntry

/**
 * Helper extension to get parent NavBackStackEntry for ViewModel scoping
 */
@Composable
private fun NavBackStackEntry.rememberParentEntry(
    navController: NavHostController
): androidx.lifecycle.ViewModelStoreOwner {
    val parentRoute = destination.parent?.route ?: NavigationRoute.MAIN_GRAPH
    return remember(this) {
        navController.getBackStackEntry(parentRoute)
    }
}

/**
 * Main navigation graph for PlantSpace
 */
@Composable
fun PlantSpaceNavGraph(
    navController: NavHostController,
    startDestination: String = NavigationRoute.AUTH_GRAPH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        // Authentication Navigation Graph
        navigation(
            startDestination = Screen.Welcome.route,
            route = NavigationRoute.AUTH_GRAPH
        ) {
            composable(
                route = Screen.Welcome.route,
                enterTransition = { fadeIn(animationSpec = tween(300)) },
                exitTransition = { fadeOut(animationSpec = tween(300)) }
            ) {
                WelcomeScreen(navController)
            }
            
            composable(route = Screen.Login.route) {
                LoginScreen(navController)
            }
            
            composable(route = Screen.Signup.route) {
                SignupScreen(navController)
            }
            
            composable(route = Screen.ForgotPassword.route) {
                ForgotPasswordScreen(navController)
            }
            
            composable(
                route = Screen.EmailVerification.route,
                arguments = listOf(navArgument("email") { 
                    type = NavType.StringType
                    defaultValue = ""
                })
            ) { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                EmailVerificationScreen(navController, email)
            }
            
            composable(route = Screen.ProfileSetup.route) {
                ProfileSetupScreen(navController)
            }
        }
        
        // Main App Navigation Graph
        navigation(
            startDestination = Screen.Home.route,
            route = NavigationRoute.MAIN_GRAPH
        ) {
            // Home Feed
            composable(route = Screen.Home.route) {
                MainScreen(navController, initialTab = 0)
            }
            
            // Explore
            composable(route = Screen.Explore.route) {
                MainScreen(navController, initialTab = 1)
            }
            
            // Messages List
            composable(route = Screen.Messages.route) {
                MainScreen(navController, initialTab = 2)
            }
            
            // Current User Profile
            composable(route = Screen.CurrentUserProfile.route) {
                MainScreen(navController, initialTab = 3)
            }

            // Profile (Other Users)
            composable(
                route = Screen.Profile.route,
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                val chatViewModel = viewModel<ChatViewModel>(
                    viewModelStoreOwner = backStackEntry
                        .rememberParentEntry(navController)
                )
                ProfileScreen(navController, userId, chatViewModel = chatViewModel)
            }
            
            // Create Post (Modal)
            composable(
                route = Screen.CreatePost.route,
                enterTransition = { fadeIn(animationSpec = tween(200)) },
                exitTransition = { fadeOut(animationSpec = tween(200)) }
            ) {
                CreatePostScreen(navController)
            }

            // Add Hashtags
            composable(
                route = Screen.AddHashtags.route,
                enterTransition = { 
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = { 
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(300)
                    )
                }
            ) {
                val hashtags = navController.previousBackStackEntry?.savedStateHandle?.get<List<String>>("current_hashtags") ?: emptyList()
                `in`.theplantsprouts.plantspace.ui.screens.post.AddHashtagsScreen(navController, initialHashtags = hashtags)
            }

            // Add Location
            composable(
                route = Screen.AddLocation.route,
                enterTransition = { 
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = { 
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(300)
                    )
                }
            ) {
                AddLocationScreen(navController = navController)
            }

            // Adjust Location
            composable(
                route = Screen.AdjustLocation.route,
                arguments = listOf(
                    navArgument("lat") { type = NavType.StringType }, // Passing as string to avoid float precision issues in route
                    navArgument("lng") { type = NavType.StringType }
                ),
                enterTransition = { 
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = { 
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(300)
                    )
                }
            ) { backStackEntry ->
                val lat = backStackEntry.arguments?.getString("lat")?.toDoubleOrNull() ?: 0.0
                val lng = backStackEntry.arguments?.getString("lng")?.toDoubleOrNull() ?: 0.0
                `in`.theplantsprouts.plantspace.ui.screens.post.AdjustLocationScreen(
                    navController = navController,
                    initialLat = lat,
                    initialLng = lng
                )
            }
            
            // Bookmarks
            composable(route = Screen.Bookmarks.route) {
                BookmarksScreen(navController)
            }
            
            // Notifications
            composable(route = Screen.Notifications.route) {
                NotificationsScreen(navController)
            }
            
            // Settings
            composable(route = Screen.Settings.route) {
                SettingsScreen(navController)
            }
            
            // Settings Subscreens - Privacy
            composable(route = Screen.PrivacySettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.privacy.PrivacySettingsScreen(navController)
            }
            
            composable(route = Screen.BlockedUsers.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.privacy.BlockedUsersScreen(navController)
            }
            
            // Settings Subscreens - Notifications
            composable(route = Screen.NotificationSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.notifications.NotificationSettingsScreen(navController)
            }
            
            // Settings Subscreens - Appearance
            composable(route = Screen.FontSizeSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.appearance.FontSizeScreen(navController)
            }
            
            composable(route = Screen.DarkModeSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.appearance.DarkModeSettingsScreen(navController)
            }
            
            composable(route = Screen.ContrastSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.appearance.ContrastSettingsScreen(navController)
            }
            
            // Settings Subscreens - Storage
            composable(route = Screen.MediaQuality.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.storage.MediaQualityScreen(navController)
            }
            
            composable(route = Screen.StorageUsage.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.storage.StorageUsageScreen(navController)
            }
            
            // Settings Subscreens - Accessibility
            composable(route = Screen.AccessibilitySettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.accessibility.AccessibilitySettingsScreen(navController)
            }
            
            // Settings Subscreens - Messages
            composable(route = Screen.ArchivedChats.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.messages.ArchivedChatsScreen(navController)
            }
            
            // Settings Subscreens - About
            composable(route = Screen.AboutApp.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.about.AboutAppScreen(navController)
            }
            
            // Analytics Dashboard
            composable(route = Screen.Analytics.route) {
                `in`.theplantsprouts.plantspace.ui.screens.analytics.AnalyticsDashboardScreen(navController)
            }

            // UptoNew News Flashcards
            composable(route = Screen.UptoNew.route) {
                `in`.theplantsprouts.plantspace.ui.screens.uptonew.UptoNewScreen(navController)
            }
            
            // Settings Subscreens - Account & Security
            composable(route = Screen.LoginActivity.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.account.LoginActivityScreen(navController)
            }
            
            composable(route = Screen.AccountVerification.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.account.AccountStatusScreen(navController)
            }
            
            composable(route = Screen.TwoFactorAuth.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.account.TwoFactorAuthScreen(navController)
            }
            
            composable(route = Screen.ChangePassword.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.account.ChangePasswordScreen(navController)
            }
            
            // Settings Subscreens - Privacy (Additional)
            composable(route = Screen.MessagePermissions.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.privacy.MessagePermissionsScreen(navController)
            }
            
            composable(route = Screen.ContentVisibility.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.privacy.ContentVisibilityScreen(navController)
            }
            
            composable(route = Screen.CommentsSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.privacy.CommentsSettingsScreen(navController)
            }
            
            // Settings Subscreens - Notifications (Additional)
            composable(route = Screen.SoundVibrationSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.notifications.SoundVibrationSettingsScreen(navController)
            }
            
            composable(route = Screen.QuietMode.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.notifications.QuietModeScreen(navController)
            }
            
            // Settings Subscreens - Messages (Additional)
            composable(route = Screen.MessageRequests.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.messages.MessageRequestsScreen(navController)
            }
            
            composable(route = Screen.ChatFolders.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.PlaceholderSettingsScreen(
                    navController = navController,
                    title = "Chat Folders",
                    subtitle = "Organize your conversations into folders"
                )
            }
            
            // Settings Subscreens - Data & Storage (Additional)
            composable(route = Screen.AutoplaySettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.PlaceholderSettingsScreen(
                    navController = navController,
                    title = "Auto-play Videos",
                    subtitle = "Control when videos play automatically"
                )
            }
            
            composable(route = Screen.DataExport.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.data.DataExportScreen(navController)
            }
            
            composable(route = Screen.ClearCache.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.storage.ClearCacheScreen(navController)
            }
            
            // Settings Subscreens - General
            composable(route = Screen.LanguageSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.PlaceholderSettingsScreen(
                    navController = navController,
                    title = "Language",
                    subtitle = "Change app language preferences"
                )
            }
            
            composable(route = Screen.RegionSettings.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.general.RegionSettingsScreen(navController)
            }
            
            // Settings Subscreens - Help & Support
            composable(route = Screen.HelpCenter.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.PlaceholderSettingsScreen(
                    navController = navController,
                    title = "Help Center",
                    subtitle = "Get help and find answers to your questions"
                )
            }
            
            // Settings Subscreens - Account Actions
            composable(route = Screen.DeactivateAccount.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.account.DeactivateAccountScreen(navController)
            }
            
            composable(route = Screen.DeleteAccount.route) {
                `in`.theplantsprouts.plantspace.ui.screens.settings.account.DeleteAccountScreen(navController)
            }
            
            // Post Detail
            composable(
                route = Screen.PostDetail.route,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getString("postId") ?: ""
                PostDetailScreen(navController, postId)
            }
            
            // Chat Detail
            composable(
                route = Screen.ChatDetail.route,
                arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
            ) { backStackEntry ->
                val conversationId = backStackEntry.arguments?.getString("conversationId") ?: ""
                val chatViewModel = viewModel<ChatViewModel>(
                    viewModelStoreOwner = backStackEntry
                        .rememberParentEntry(navController)
                )
                ChatDetailScreen(navController, conversationId, chatViewModel)
            }

            // New Chat
            composable(
                route = Screen.NewChat.route,
                enterTransition = { fadeIn(animationSpec = tween(200)) },
                exitTransition = { fadeOut(animationSpec = tween(200)) }
            ) { backStackEntry ->
                val chatViewModel = viewModel<ChatViewModel>(
                    viewModelStoreOwner = backStackEntry
                        .rememberParentEntry(navController)
                )
                `in`.theplantsprouts.plantspace.ui.screens.messages.NewChatScreen(
                    navController = navController,
                    chatViewModel = chatViewModel
                )
            }
            
            // Edit Profile
            composable(route = Screen.EditProfile.route) {
                EditProfileScreen(navController)
            }
            
            // Search Results
            composable(
                route = Screen.SearchResults.route,
                arguments = listOf(navArgument("query") { type = NavType.StringType })
            ) { backStackEntry ->
                val query = backStackEntry.arguments?.getString("query") ?: ""
                SearchResultsScreen(navController, query)
            }
            
            // Search Filter
            composable(
                route = Screen.SearchFilter.route,
                enterTransition = { 
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = { 
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(300)
                    )
                }
            ) {
                `in`.theplantsprouts.plantspace.ui.screens.explore.SearchFilterScreen(navController)
            }

            // User List (Followers/Following)
            composable(
                route = Screen.UserList.route,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("type") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                val type = backStackEntry.arguments?.getString("type") ?: ""
                `in`.theplantsprouts.plantspace.ui.screens.profile.UserListScreen(navController, userId, type)
            }
        }
    }
}
