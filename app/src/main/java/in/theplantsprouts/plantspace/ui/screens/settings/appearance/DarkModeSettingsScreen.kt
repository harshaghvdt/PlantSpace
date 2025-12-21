package `in`.theplantsprouts.plantspace.ui.screens.settings.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.preferences.DarkMode
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsTopBar
import `in`.theplantsprouts.plantspace.ui.viewmodel.ThemeViewModel

/**
 * Dark Mode Settings Screen - Configure dark mode preferences
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DarkModeSettingsScreen(
    navController: NavController,
    themeViewModel: ThemeViewModel = viewModel()
) {
    val darkMode by themeViewModel.darkMode.collectAsState()
    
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
            // Preview card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (darkMode == DarkMode.DARK) 
                            MaterialTheme.colorScheme.inverseSurface
                        else 
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = when (darkMode) {
                                DarkMode.LIGHT -> Icons.Default.LightMode
                                DarkMode.DARK -> Icons.Default.DarkMode
                                DarkMode.SYSTEM -> Icons.Default.SettingsBrightness
                            },
                            contentDescription = null,
                            tint = if (darkMode == DarkMode.DARK)
                                MaterialTheme.colorScheme.inverseOnSurface
                            else
                                MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = when (darkMode) {
                                DarkMode.LIGHT -> "Light Mode Active"
                                DarkMode.DARK -> "Dark Mode Active"
                                DarkMode.SYSTEM -> "Following System"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (darkMode == DarkMode.DARK)
                                MaterialTheme.colorScheme.inverseOnSurface
                            else
                                MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when (darkMode) {
                                DarkMode.LIGHT -> "Bright and vibrant interface"
                                DarkMode.DARK -> "Easy on the eyes in low light"
                                DarkMode.SYSTEM -> "Switches with device settings"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (darkMode == DarkMode.DARK)
                                MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f)
                            else
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            
            // Dark mode options
            item {
                Card {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                    ) {
                        DarkModeOption(
                            mode = DarkMode.LIGHT,
                            isSelected = darkMode == DarkMode.LIGHT,
                            onClick = { themeViewModel.setDarkMode(DarkMode.LIGHT) }
                        )
                        
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        
                        DarkModeOption(
                            mode = DarkMode.DARK,
                            isSelected = darkMode == DarkMode.DARK,
                            onClick = { themeViewModel.setDarkMode(DarkMode.DARK) }
                        )
                        
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        
                        DarkModeOption(
                            mode = DarkMode.SYSTEM,
                            isSelected = darkMode == DarkMode.SYSTEM,
                            onClick = { themeViewModel.setDarkMode(DarkMode.SYSTEM) }
                        )
                    }
                }
            }
            
            // Info cards
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TipsAndUpdates,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Column {
                                Text(
                                    text = "Tip: System Default",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Choose 'System Default' to automatically switch between light and dark based on your device settings.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
            
            // Battery saving tip
            if (darkMode == DarkMode.DARK) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Dark mode can help save battery life on OLED screens.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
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
            title = "Dark Mode",
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun DarkModeOption(
    mode: DarkMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = isSelected,
            onClick = null
        )
        
        Icon(
            imageVector = when (mode) {
                DarkMode.LIGHT -> Icons.Default.LightMode
                DarkMode.DARK -> Icons.Default.DarkMode
                DarkMode.SYSTEM -> Icons.Default.SettingsBrightness
            },
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary
                   else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = when (mode) {
                        DarkMode.LIGHT -> "Light"
                        DarkMode.DARK -> "Dark"
                        DarkMode.SYSTEM -> "System Default"
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                if (mode == DarkMode.SYSTEM) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text("Recommended", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            
            Text(
                text = when (mode) {
                    DarkMode.LIGHT -> "Always use light theme"
                    DarkMode.DARK -> "Always use dark theme"
                    DarkMode.SYSTEM -> "Follow device settings"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
