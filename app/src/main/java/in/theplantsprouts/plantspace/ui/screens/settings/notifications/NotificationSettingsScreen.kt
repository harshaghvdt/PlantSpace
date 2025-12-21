package `in`.theplantsprouts.plantspace.ui.screens.settings.notifications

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
import `in`.theplantsprouts.plantspace.data.preferences.NotificationChannel
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsSwitchItem
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsTopBar
import `in`.theplantsprouts.plantspace.ui.viewmodel.NotificationPreferencesViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.NotificationPreferencesViewModelFactory

/**
 * Notification Settings Screen - Granular notification channel controls
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: NotificationPreferencesViewModel = viewModel(
        factory = NotificationPreferencesViewModelFactory(context)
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
            // Info card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Choose which notifications you want to receive from PlantSpace",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            // Notification channels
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
                        Text(
                            text = "Activity Notifications",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.WaterDrop,
                            title = "Waters 💧 (Likes)",
                            subtitle = "When someone waters your sprout",
                            checked = settings.channels[NotificationChannel.LIKES] ?: true,
                            onCheckedChange = { 
                                viewModel.toggleChannel(NotificationChannel.LIKES, it)
                            },
                            enabled = settings.pushEnabled
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.LocalFlorist,
                            title = "Fertilizes 🌱 (Comments)",
                            subtitle = "When someone comments on your sprout",
                            checked = settings.channels[NotificationChannel.COMMENTS] ?: true,
                            onCheckedChange = { 
                                viewModel.toggleChannel(NotificationChannel.COMMENTS, it)
                            },
                            enabled = settings.pushEnabled
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Share,
                            title = "Propagates 🌿 (Shares)",
                            subtitle = "When someone shares your sprout",
                            checked = settings.channels[NotificationChannel.SHARES] ?: true,
                            onCheckedChange = { 
                                viewModel.toggleChannel(NotificationChannel.SHARES, it)
                            },
                            enabled = settings.pushEnabled
                        )
                    }
                }
            }
            
            // Social notifications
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
                        Text(
                            text = "Social Notifications",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.PersonAdd,
                            title = "New Followers 🪴",
                            subtitle = "When someone follows you",
                            checked = settings.channels[NotificationChannel.FOLLOWS] ?: true,
                            onCheckedChange = { 
                                viewModel.toggleChannel(NotificationChannel.FOLLOWS, it)
                            },
                            enabled = settings.pushEnabled
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.AlternateEmail,
                            title = "Mentions 👋",
                            subtitle = "When someone mentions you",
                            checked = settings.channels[NotificationChannel.MENTIONS] ?: true,
                            onCheckedChange = { 
                                viewModel.toggleChannel(NotificationChannel.MENTIONS, it)
                            },
                            enabled = settings.pushEnabled
                        )
                    }
                }
            }
            
            // Messages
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
                        Text(
                            text = "Messages",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Message,
                            title = "Direct Messages 💬",
                            subtitle = "When you receive a new message",
                            checked = settings.channels[NotificationChannel.MESSAGES] ?: true,
                            onCheckedChange = { 
                                viewModel.toggleChannel(NotificationChannel.MESSAGES, it)
                            },
                            enabled = settings.pushEnabled
                        )
                    }
                }
            }
            
            // Post updates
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
                        Text(
                            text = "Updates",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Update,
                            title = "Post Updates",
                            subtitle = "Activity on posts you've interacted with",
                            checked = settings.channels[NotificationChannel.POST_UPDATES] ?: true,
                            onCheckedChange = { 
                                viewModel.toggleChannel(NotificationChannel.POST_UPDATES, it)
                            },
                            enabled = settings.pushEnabled
                        )
                    }
                }
            }
            
            // Disabled state message
            if (!settings.pushEnabled) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Push notifications are disabled. Enable them in main Settings to receive notifications.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        SettingsTopBar(
            title = "Notification Settings",
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter)
        )
    }
}
