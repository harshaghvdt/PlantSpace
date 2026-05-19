package `in`.theplantsprouts.plantspace.ui.navigation

/**
 * Sealed class representing all screens/destinations in PlantSpace
 */
sealed class Screen(val route: String) {
    // Authentication screens
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object ForgotPassword : Screen("forgot_password")
    object EmailVerification : Screen("email_verification?email={email}") {
        fun createRoute(email: String) = "email_verification?email=$email"
    }
    object ProfileSetup : Screen("profile_setup")
    
    // Main app screens
    object Home : Screen("home")
    object Explore : Screen("explore")
    object Messages : Screen("messages")
    object Profile : Screen("profile/{userId}") {
        fun createRoute(userId: String) = "profile/$userId"
    }
    object CurrentUserProfile : Screen("profile/me")
    
    // Feature screens
    object UptoNew : Screen("uptonew")
    object CreatePost : Screen("create_post")
    object AddHashtags : Screen("add_hashtags")
    object AddLocation : Screen("add_location")
    object AdjustLocation : Screen("adjust_location/{lat}/{lng}") {
        fun createRoute(lat: Double, lng: Double) = "adjust_location/$lat/$lng"
    }
    object Bookmarks : Screen("bookmarks")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object Analytics : Screen("analytics")
    
    // Detail screens
    object PostDetail : Screen("post/{postId}") {
        fun createRoute(postId: String) = "post/$postId"
    }
    object ChatDetail : Screen("chat/{conversationId}") {
        fun createRoute(conversationId: String) = "chat/$conversationId"
    }
    object EditProfile : Screen("edit_profile")
    object NewChat : Screen("new_chat")
    object SearchResults : Screen("search?query={query}") {
        fun createRoute(query: String) = "search?query=$query"
    }
    object SearchFilter : Screen("search_filter")
    object UserList : Screen("user_list/{userId}/{type}") {
        fun createRoute(userId: String, type: String) = "user_list/$userId/$type"
    }
    
    // Settings subscreens - Privacy & Security
    object PrivacySettings : Screen("privacy_settings")
    object MessagePermissions : Screen("message_permissions")
    object ContentVisibility : Screen("content_visibility")
    object CommentsSettings : Screen("comments_settings")
    object BlockedUsers : Screen("blocked_users")
    
    // Settings subscreens - Account & Security
    object TwoFactorAuth : Screen("two_factor_auth")
    object LoginActivity : Screen("login_activity")
    object ChangePassword : Screen("change_password")
    object AccountVerification : Screen("account_verification")
    
    // Settings subscreens - Notifications
    object NotificationSettings : Screen("notification_settings")
    object SoundVibrationSettings : Screen("sound_vibration_settings")
    object QuietMode : Screen("quiet_mode")
    
    // Settings subscreens - Appearance
    object FontSizeSettings : Screen("font_size_settings")
    object DarkModeSettings : Screen("dark_mode_settings")
    object ContrastSettings : Screen("contrast_settings")
    
    // Settings subscreens - Data & Storage
    object MediaQuality : Screen("media_quality")
    object StorageUsage : Screen("storage_usage")
    object DataExport : Screen("data_export")
    object AutoplaySettings : Screen("autoplay_settings")
    
    // Settings subscreens - Accessibility
    object AccessibilitySettings : Screen("accessibility_settings")
    
    // Settings subscreens - Messages & Chat
    object MessageRequests : Screen("message_requests")
    object ArchivedChats : Screen("archived_chats")
    object ChatFolders : Screen("chat_folders")
    
    // Settings subscreens - General
    object LanguageSettings : Screen("language_settings")
    object RegionSettings : Screen("region_settings")
    
    // Settings subscreens - About & Support
    object AboutApp : Screen("about_app")
    object Licenses : Screen("licenses")
    object WhatsNew : Screen("whats_new")
    object HelpCenter : Screen("help_center")
    
    // Settings subscreens - Account Actions
    object DeactivateAccount : Screen("deactivate_account")
    object DeleteAccount : Screen("delete_account")
    object ClearCache : Screen("clear_cache")
}

/**
 * Navigation graph routes
 */
object NavigationRoute {
    const val AUTH_GRAPH = "auth_graph"
    const val MAIN_GRAPH = "main_graph"
}
