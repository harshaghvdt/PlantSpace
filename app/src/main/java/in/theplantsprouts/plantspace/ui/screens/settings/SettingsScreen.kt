package `in`.theplantsprouts.plantspace.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.preferences.DarkMode

import `in`.theplantsprouts.plantspace.data.repository.UserRepository
import `in`.theplantsprouts.plantspace.ui.components.MainScaffold
import `in`.theplantsprouts.plantspace.ui.components.UniversalBottomCapsule
import `in`.theplantsprouts.plantspace.ui.components.UniversalTopBar
import `in`.theplantsprouts.plantspace.ui.navigation.NavigationRoute
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.*

/**
 * Settings Screen - Comprehensive app settings and preferences
 */
@Composable
fun SettingsScreen(
    navController: NavController,
    themeViewModel: ThemeViewModel = viewModel()
) {
    val context = LocalContext.current
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(context, UserRepository())
    )
    
    val darkMode by themeViewModel.darkMode.collectAsState()
    val settingsState by settingsViewModel.settingsState.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 140.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // ACCOUNT SECTION
            item {
                SettingsSection(
                    title = "Account",
                    icon = Icons.Default.Person,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Person,
                            title = "Edit Profile",
                            subtitle = "Update your info",
                            onClick = { navController.navigate(Screen.EditProfile.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Lock,
                            title = "Change Password",
                            subtitle = "Update your password",
                            onClick = { navController.navigate(Screen.ChangePassword.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.VerifiedUser,
                            title = "Two-Factor Authentication",
                            subtitle = if (settingsState.is2FAEnabled) "Enabled" else "Recommended",
                            badge = if (!settingsState.is2FAEnabled) "NEW" else null,
                            onClick = { navController.navigate(Screen.TwoFactorAuth.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Block,
                            title = "Blocked Users",
                            subtitle = "${settingsState.blockedUsersCount} blocked",
                            onClick = { navController.navigate(Screen.BlockedUsers.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.DevicesOther,
                            title = "Login Activity",
                            subtitle = "Manage active sessions",
                            onClick = { navController.navigate(Screen.LoginActivity.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Verified,
                            title = "Account Status",
                            subtitle = if (settingsState.isVerified) "Verified ✓" else "Not verified",
                            onClick = { navController.navigate(Screen.AccountVerification.route) }
                        )
                    )
                )
            }
            
            // PRIVACY & SECURITY SECTION
            item {
                SettingsSection(
                    title = "Privacy & Security",
                    icon = Icons.Default.Security,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Lock,
                            title = "Account Privacy",
                            subtitle = if (settingsState.privacy.isPrivateAccount) "Private" else "Public",
                            onClick = { navController.navigate(Screen.PrivacySettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Message,
                            title = "Who Can Message You",
                            subtitle = settingsState.privacy.messagePermissionLabel,
                            onClick = { navController.navigate(Screen.MessagePermissions.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Visibility,
                            title = "Who Can See Your Content",
                            subtitle = "Posts, followers, garden",
                            onClick = { navController.navigate(Screen.ContentVisibility.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Comment,
                            title = "Comments & Mentions",
                            subtitle = "Control interactions",
                            onClick = { navController.navigate(Screen.CommentsSettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Shield,
                            title = "End-to-End Encryption",
                            subtitle = "Your messages are encrypted",
                            trailing = {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = { /* Show E2EE info dialog */ }
                        )
                    )
                )
            }
            
            // NOTIFICATIONS SECTION
            item {
                SettingsSection(
                    title = "Notifications",
                    icon = Icons.Default.Notifications,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Notifications,
                            title = "Push Notifications",
                            subtitle = "Receive notifications",
                            trailing = {
                                Switch(
                                    checked = settingsState.notification.pushEnabled,
                                    onCheckedChange = { /* Toggle push */ },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            },
                            onClick = { /* Toggle push */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Tune,
                            title = "Notification Settings",
                            subtitle = "Customize what you receive",
                            enabled = settingsState.notification.pushEnabled,
                            onClick = { navController.navigate(Screen.NotificationSettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.VolumeUp,
                            title = "Sound & Vibration",
                            subtitle = "Notification alerts",
                            onClick = { navController.navigate(Screen.SoundVibrationSettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.DoNotDisturb,
                            title = "Quiet Mode",
                            subtitle = if (settingsState.notification.quietModeEnabled) "Active" else "Pause notifications",
                            onClick = { navController.navigate(Screen.QuietMode.route) }
                        )
                    )
                )
            }
            
            // APPEARANCE SECTION
            item {
                SettingsSection(
                    title = "Appearance",
                    icon = Icons.Default.Palette,
                    items = listOf(

                        SettingsItem(
                            icon = Icons.Default.DarkMode,
                            title = "Dark Mode",
                            subtitle = when (darkMode) {
                                DarkMode.LIGHT -> "Light"
                                DarkMode.DARK -> "Dark"
                                DarkMode.SYSTEM -> "System Default"
                            },
                            onClick = { navController.navigate(Screen.DarkModeSettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.TextFields,
                            title = "Font Size",
                            subtitle = settingsState.accessibility.fontSizeLabel,
                            onClick = { navController.navigate(Screen.FontSizeSettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Animation,
                            title = "Reduce Animations",
                            subtitle = "Minimize motion effects",
                            trailing = {
                                Switch(
                                    checked = settingsState.accessibility.reduceAnimations,
                                    onCheckedChange = { /* Toggle */ },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            },
                            onClick = { /* Toggle */ }
                        )
                    )
                )
            }
            
            // MESSAGES & CHAT SECTION
            item {
                SettingsSection(
                    title = "Messages & Chat",
                    icon = Icons.Default.Chat,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Inbox,
                            title = "Message Requests",
                            subtitle = "${settingsState.messageRequestsCount} pending",
                            onClick = { navController.navigate(Screen.MessageRequests.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Archive,
                            title = "Archived Conversations",
                            subtitle = "${settingsState.archivedChatsCount} archived",
                            onClick = { navController.navigate(Screen.ArchivedChats.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Folder,
                            title = "Chat Folders",
                            subtitle = "Organize conversations",
                            onClick = { navController.navigate(Screen.ChatFolders.route) }
                        )
                    )
                )
            }
            
            // DATA & STORAGE SECTION
            item {
                SettingsSection(
                    title = "Data & Storage",
                    icon = Icons.Default.Storage,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.DataSaverOn,
                            title = "Data Saver",
                            subtitle = "Reduce data usage",
                            trailing = {
                                Switch(
                                    checked = settingsState.storage.dataSaverEnabled,
                                    onCheckedChange = { /* Toggle */ },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            },
                            onClick = { /* Toggle */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.HighQuality,
                            title = "Media Quality",
                            subtitle = "WiFi: ${settingsState.storage.wifiQualityLabel}",
                            onClick = { navController.navigate(Screen.MediaQuality.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.PlayCircle,
                            title = "Auto-play Videos",
                            subtitle = settingsState.general.autoPlayLabel,
                            onClick = { navController.navigate(Screen.AutoplaySettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.FolderOpen,
                            title = "Storage Usage",
                            subtitle = "${settingsState.cacheSize} MB cached",
                            onClick = { navController.navigate(Screen.StorageUsage.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.CleaningServices,
                            title = "Clear Cache",
                            subtitle = "Free up space",
                            onClick = { navController.navigate(Screen.ClearCache.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Download,
                            title = "Download Your Data",
                            subtitle = "Export your PlantSpace data",
                            onClick = { navController.navigate(Screen.DataExport.route) }
                        )
                    )
                )
            }
            
            // ACCESSIBILITY SECTION
            item {
                SettingsSection(
                    title = "Accessibility",
                    icon = Icons.Default.Accessible,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Vibration,
                            title = "Haptic Feedback",
                            subtitle = "Tactile responses",
                            trailing = {
                                Switch(
                                    checked = settingsState.accessibility.hapticEnabled,
                                    onCheckedChange = { /* Toggle */ },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            },
                            onClick = { /* Toggle */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.VolumeUp,
                            title = "Sound Effects",
                            subtitle = "Audio feedback",
                            trailing = {
                                Switch(
                                    checked = settingsState.accessibility.soundEnabled,
                                    onCheckedChange = { /* Toggle */ },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            },
                            onClick = { /* Toggle */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Contrast,
                            title = "Color Contrast",
                            subtitle = settingsState.accessibility.contrastModeLabel,
                            onClick = { navController.navigate(Screen.ContrastSettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.TouchApp,
                            title = "Larger Touch Targets",
                            subtitle = "Easier tapping",
                            trailing = {
                                Switch(
                                    checked = settingsState.accessibility.largerTouchTargets,
                                    onCheckedChange = { /* Toggle */ },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            },
                            onClick = { /* Toggle */ }
                        )
                    )
                )
            }
            
            // GENERAL SECTION
            item {
                SettingsSection(
                    title = "General",
                    icon = Icons.Default.Settings,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Language,
                            title = "Language",
                            subtitle = settingsState.general.languageLabel,
                            onClick = { navController.navigate(Screen.LanguageSettings.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Public,
                            title = "Country/Region",
                            subtitle = settingsState.general.countryLabel,
                            onClick = { navController.navigate(Screen.RegionSettings.route) }
                        )
                    )
                )
            }
            
            // ANALYTICS SECTION
            item {
                SettingsSection(
                    title = "Analytics",
                    icon = Icons.Default.Analytics,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Insights,
                            title = "View Analytics Dashboard",
                            subtitle = "Track your growth",
                            badge = "NEW",
                            onClick = { navController.navigate(Screen.Analytics.route) }
                        )
                    )
                )
            }
            
            // ABOUT & SUPPORT SECTION
            item {
                SettingsSection(
                    title = "About & Support",
                    icon = Icons.Default.Info,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.HelpCenter,
                            title = "Help Center",
                            subtitle = "Get help and support",
                            onClick = { navController.navigate(Screen.HelpCenter.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.ContactSupport,
                            title = "Contact Support",
                            subtitle = "Reach our team",
                            onClick = { /* Contact support */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.ReportProblem,
                            title = "Report a Problem",
                            subtitle = "Send feedback",
                            onClick = { /* Report issue */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Description,
                            title = "Terms of Service",
                            onClick = { /* Open terms */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.PrivacyTip,
                            title = "Privacy Policy",
                            onClick = { /* Open privacy */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Groups,
                            title = "Community Guidelines",
                            onClick = { /* Open guidelines */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Info,
                            title = "About PlantSpace",
                            subtitle = "Version 1.0.0",
                            onClick = { navController.navigate(Screen.AboutApp.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Star,
                            title = "Rate Us",
                            subtitle = "Share your feedback",
                            onClick = { /* Open Play Store */ }
                        )
                    )
                )
            }
            
            // DANGER ZONE SECTION
            item {
                DangerZoneSection(
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.PersonOff,
                            title = "Deactivate Account",
                            subtitle = "Temporarily disable",
                            onClick = { navController.navigate(Screen.DeactivateAccount.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.DeleteForever,
                            title = "Delete Account",
                            subtitle = "Permanently remove",
                            onClick = { navController.navigate(Screen.DeleteAccount.route) }
                        )
                    )
                )
            }
            
            // LOGOUT BUTTON
            item {
                LogoutButton(
                    onClick = {
                        settingsViewModel.logout {
                            navController.navigate(NavigationRoute.AUTH_GRAPH) {
                                popUpTo(NavigationRoute.MAIN_GRAPH) { inclusive = true }
                            }
                        }
                    }
                )
            }
            
            // Spacing at bottom
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Universal Top Bar
        UniversalTopBar(
            currentRoute = Screen.Settings.route,
            onNavigate = { route ->
                if (route != Screen.Settings.route) {
                    navController.navigate(route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter)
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
                // Already on settings
            },
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomEnd)
        )
    }
}
