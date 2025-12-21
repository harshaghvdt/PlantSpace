package `in`.theplantsprouts.plantspace.ui.screens.settings.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsItem
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsSection

/**
 * About App Screen - App information, version, and credits
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutAppScreen(
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About PlantSpace") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App icon and name
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFlorist,
                            contentDescription = "PlantSpace",
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "🌱 PlantSpace",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Version 1.0.0",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "A plant-themed social media app",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            
            // App info
            item {
                SettingsSection(
                    title = "App Information",
                    icon = Icons.Default.Info,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Update,
                            title = "What's New",
                            subtitle = "See latest features and updates",
                            onClick = { navController.navigate(Screen.WhatsNew.route) }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Code,
                            title = "Build Number",
                            subtitle = "100",
                            onClick = { }
                        ),
                        SettingsItem(
                            icon = Icons.Default.CalendarToday,
                            title = "Release Date",
                            subtitle = "December 2025",
                            onClick = { }
                        )
                    )
                )
            }
            
            // Legal
            item {
                SettingsSection(
                    title = "Legal",
                    icon = Icons.Default.Gavel,
                    items = listOf(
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
                            icon = Icons.Default.Copyright,
                            title = "Open Source Licenses",
                            subtitle = "View third-party licenses",
                            onClick = { navController.navigate(Screen.Licenses.route) }
                        )
                    )
                )
            }
            
            // Connect
            item {
                SettingsSection(
                    title = "Connect",
                    icon = Icons.Default.Share,
                    items = listOf(
                        SettingsItem(
                            icon = Icons.Default.Web,
                            title = "Website",
                            subtitle = "plantspace.app",
                            onClick = { /* Open website */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.Email,
                            title = "Contact Us",
                            subtitle = "support@plantspace.app",
                            onClick = { /* Open email */ }
                        ),
                        SettingsItem(
                            icon = Icons.Default.BugReport,
                            title = "Report a Bug",
                            onClick = { /* Open bug report */ }
                        )
                    )
                )
            }
            
            // Credits card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Made with 🌿 and ☕",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "PlantSpace is built with Jetpack Compose and Material Design 3",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            
            // Copyright
            item {
                Text(
                    text = "© 2025 PlantSpace. All rights reserved.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        }
    }
}
