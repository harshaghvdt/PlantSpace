package `in`.theplantsprouts.plantspace.ui.screens.settings.accessibility

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
import `in`.theplantsprouts.plantspace.ui.viewmodel.AccessibilityViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.AccessibilityViewModelFactory

/**
 * Accessibility Settings Screen - Configure accessibility features
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilitySettingsScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: AccessibilityViewModel = viewModel(
        factory = AccessibilityViewModelFactory(context)
    )
    
    val settings by viewModel.settings.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 100.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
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
                            imageVector = Icons.Default.Accessible,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Make PlantSpace easier to use with these accessibility features",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            // Visual settings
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
                            text = "Visual",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SettingsItem(
                            icon = Icons.Default.TextFields,
                            title = "Font Size",
                            subtitle = settings.fontSizeLabel,
                            onClick = { navController.navigate(Screen.FontSizeSettings.route) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsItem(
                            icon = Icons.Default.Contrast,
                            title = "Color Contrast",
                            subtitle = settings.contrastModeLabel,
                            onClick = { navController.navigate(Screen.ContrastSettings.route) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Animation,
                            title = "Reduce Animations",
                            subtitle = "Minimize motion effects",
                            checked = settings.reduceAnimations,
                            onCheckedChange = { viewModel.toggleReduceAnimations(it) }
                        )
                    }
                }
            }
            
            // Interaction settings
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
                            text = "Interaction",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.TouchApp,
                            title = "Larger Touch Targets",
                            subtitle = "Make buttons easier to tap",
                            checked = settings.largerTouchTargets,
                            onCheckedChange = { viewModel.toggleLargerTouchTargets(it) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.Vibration,
                            title = "Haptic Feedback",
                            subtitle = "Feel vibrations when tapping",
                            checked = settings.hapticEnabled,
                            onCheckedChange = { viewModel.toggleHaptic(it) }
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 40.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.VolumeUp,
                            title = "Sound Effects",
                            subtitle = "Hear sounds for actions",
                            checked = settings.soundEnabled,
                            onCheckedChange = { viewModel.toggleSound(it) }
                        )
                    }
                }
            }
            
            // Screen reader settings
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
                            text = "Screen Reader",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SettingsSwitchItem(
                            icon = Icons.Default.RecordVoiceOver,
                            title = "Screen Reader Optimizations",
                            subtitle = "Improve TalkBack experience",
                            checked = settings.screenReaderOptimized,
                            onCheckedChange = { viewModel.toggleScreenReaderOptimized(it) }
                        )
                    }
                }
            }
            
            // Help card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Need more help?",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = "Visit device Settings > Accessibility for system-wide features like TalkBack, magnification, and more.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(start = 36.dp)
                        )
                    }
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        SettingsTopBar(
            title = "Accessibility",
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
