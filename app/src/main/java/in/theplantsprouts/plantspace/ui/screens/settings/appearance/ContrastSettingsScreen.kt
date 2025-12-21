package `in`.theplantsprouts.plantspace.ui.screens.settings.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.preferences.ContrastMode
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsTopBar
import `in`.theplantsprouts.plantspace.ui.viewmodel.AccessibilityViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.AccessibilityViewModelFactory

/**
 * Contrast Settings Screen - Configure color contrast
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContrastSettingsScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: AccessibilityViewModel = viewModel(
        factory = AccessibilityViewModelFactory(context)
    )
    
    val settings by viewModel.settings.collectAsState()
    val currentMode = settings.contrastMode
    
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
            // Preview cards
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Normal contrast preview
                    ContrastPreviewCard(
                        mode = ContrastMode.NORMAL,
                        isSelected = currentMode == ContrastMode.NORMAL
                    )
                    
                    // High contrast preview
                    ContrastPreviewCard(
                        mode = ContrastMode.HIGH,
                        isSelected = currentMode == ContrastMode.HIGH
                    )
                }
            }
            
            // Options
            item {
                Text(
                    text = "Contrast Mode",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            item {
                Card {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                    ) {
                        ContrastOption(
                            mode = ContrastMode.NORMAL,
                            isSelected = currentMode == ContrastMode.NORMAL,
                            onClick = { viewModel.setContrastMode(ContrastMode.NORMAL) }
                        )
                        
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        
                        ContrastOption(
                            mode = ContrastMode.HIGH,
                            isSelected = currentMode == ContrastMode.HIGH,
                            onClick = { viewModel.setContrastMode(ContrastMode.HIGH) }
                        )
                    }
                }
            }
            
            // Info card
            item {
                Card(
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
                                text = "About High Contrast",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = "High contrast mode increases the difference between text and background colors, making content easier to read. This is especially helpful for users with visual impairments or in bright environments.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(start = 36.dp)
                        )
                    }
                }
            }
            
            // Accessibility tip
            if (currentMode == ContrastMode.HIGH) {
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
                                imageVector = Icons.Default.Accessible,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "High contrast mode is now active. Text and UI elements will have stronger colors for better visibility.",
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
            title = "Color Contrast",
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun ContrastPreviewCard(
    mode: ContrastMode,
    isSelected: Boolean
) {
    val backgroundColor = when (mode) {
        ContrastMode.NORMAL -> MaterialTheme.colorScheme.surface
        ContrastMode.HIGH -> Color(0xFF000000) // Pure black for high contrast
    }
    
    val textColor = when (mode) {
        ContrastMode.NORMAL -> MaterialTheme.colorScheme.onSurface
        ContrastMode.HIGH -> Color(0xFFFFFFFF) // Pure white for high contrast
    }
    
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    
    Card(
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 3.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = textColor
                )
                
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "The quick brown fox jumps over the lazy dog",
                style = MaterialTheme.typography.bodyLarge,
                color = textColor
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Sample text showing contrast level",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sample buttons
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (mode == ContrastMode.HIGH)
                                Color(0xFFFFFFFF)
                            else
                                MaterialTheme.colorScheme.primaryContainer
                        )
                )
                
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (mode == ContrastMode.HIGH)
                                Color(0xFFCCCCCC)
                            else
                                MaterialTheme.colorScheme.secondaryContainer
                        )
                )
                
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (mode == ContrastMode.HIGH)
                                Color(0xFF888888)
                            else
                                MaterialTheme.colorScheme.tertiaryContainer
                        )
                )
            }
        }
    }
}

@Composable
private fun ContrastOption(
    mode: ContrastMode,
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
                ContrastMode.NORMAL -> Icons.Default.Contrast
                ContrastMode.HIGH -> Icons.Default.HighQuality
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
                    text = mode.label,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                if (mode == ContrastMode.NORMAL) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text("Default", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            
            Text(
                text = when (mode) {
                    ContrastMode.NORMAL -> "Standard colors and contrast"
                    ContrastMode.HIGH -> "Stronger colors for better visibility"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
