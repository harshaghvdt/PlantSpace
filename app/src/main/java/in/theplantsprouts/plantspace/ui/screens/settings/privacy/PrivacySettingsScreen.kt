package `in`.theplantsprouts.plantspace.ui.screens.settings.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsItem
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsSection
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsSwitchItem
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsTopBar
import `in`.theplantsprouts.plantspace.ui.viewmodel.PrivacyViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.PrivacyViewModelFactory

/**
 * Privacy Settings Screen - Main hub for all privacy controls
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: PrivacyViewModel = viewModel(
        factory = PrivacyViewModelFactory(context)
    )
    
    val settings by viewModel.settings.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 100.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Account Privacy
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingsSwitchItem(
                            icon = Icons.Default.Lock,
                            title = "Private Account",
                            subtitle = "Only approved followers can see your posts",
                            checked = settings.isPrivateAccount,
                            onCheckedChange = { viewModel.togglePrivateAccount(it) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Circle,
                            title = "Activity Status",
                            subtitle = "Show when you're active on PlantSpace",
                            checked = settings.showActivityStatus,
                            onCheckedChange = { viewModel.toggleActivityStatus(it) }
                        )
                    }
                }
            }
            
            // Interactions
            item {
                SettingsSection(
                    title = "Interactions",
                    icon = Icons.Default.People,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Message,
                            title = "Who Can Message You",
                            subtitle = settings.messagePermissionLabel,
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
                            subtitle = settings.commentPermissionLabel,
                            onClick = { navController.navigate(Screen.CommentsSettings.route) }
                        )
                    )
                )
            }
            
            // Message Security
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingsSwitchItem(
                            icon = Icons.Default.DoneAll,
                            title = "Read Receipts",
                            subtitle = "Let others see when you read messages",
                            checked = settings.showReadReceipts,
                            onCheckedChange = { viewModel.toggleReadReceipts(it) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Screenshot,
                            title = "Allow Screenshots",
                            subtitle = "Let others screenshot your posts",
                            checked = settings.allowScreenshots,
                            onCheckedChange = { viewModel.toggleAllowScreenshots(it) }
                        )
                    }
                }
            }
            
            // Content Visibility
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingsSwitchItem(
                            icon = Icons.Default.Group,
                            title = "Show Followers List",
                            subtitle = "Let others see who follows you",
                            checked = settings.showFollowersList,
                            onCheckedChange = { viewModel.toggleShowFollowersList(it) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.PersonAdd,
                            title = "Show Following List",
                            subtitle = "Let others see who you follow",
                            checked = settings.showFollowingList,
                            onCheckedChange = { viewModel.toggleShowFollowingList(it) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Public,
                            title = "Show Posts to Public",
                            subtitle = "Make posts visible to non-followers",
                            checked = settings.showPostsToPublic,
                            onCheckedChange = { viewModel.toggleShowPostsToPublic(it) },
                            enabled = !settings.isPrivateAccount
                        )
                    }
                }
            }
            
            // Security
            item {
                SettingsSection(
                    title = "Security",
                    icon = Icons.Default.Security,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Shield,
                            title = "End-to-End Encryption",
                            subtitle = "Your messages are encrypted",
                            trailing = {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = { /* Show E2EE info dialog */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Block,
                            title = "Blocked Accounts",
                            subtitle = "Manage blocked users",
                            onClick = { navController.navigate(Screen.BlockedUsers.route) }
                        )
                    )
                )
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        SettingsTopBar(
            title = "Privacy & Security",
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter)
        )
    }
}
