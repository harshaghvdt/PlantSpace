package `in`.theplantsprouts.plantspace.ui.screens.settings.appearance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.preferences.FontSize
import `in`.theplantsprouts.plantspace.ui.viewmodel.AccessibilityViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.AccessibilityViewModelFactory

/**
 * Font Size Settings Screen - Choose font size with preview
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontSizeScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: AccessibilityViewModel = viewModel(
        factory = AccessibilityViewModelFactory(context)
    )
    
    val settings by viewModel.settings.collectAsState()
    val currentFontSize = settings.fontSize
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Font Size") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preview card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.TextFields,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Preview",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * currentFontSize.scaleFactor).sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "The quick brown fox jumps over the lazy dog",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value * currentFontSize.scaleFactor).sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This is how text will appear in the app",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value * currentFontSize.scaleFactor).sp
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            
            // Font size options
            item {
                Card {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                    ) {
                        FontSize.values().forEachIndexed { index, fontSize ->
                            FontSizeOption(
                                fontSize = fontSize,
                                isSelected = currentFontSize == fontSize,
                                onClick = { viewModel.setFontSize(fontSize) }
                            )
                            
                            if (index < FontSize.values().size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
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
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Font size changes will apply throughout the app. Larger sizes improve readability.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FontSizeOption(
    fontSize: FontSize,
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
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fontSize.label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = when (fontSize) {
                    FontSize.SMALL -> "Compact and space-efficient"
                    FontSize.MEDIUM -> "Recommended for most users"
                    FontSize.LARGE -> "Easier to read"
                    FontSize.EXTRA_LARGE -> "Maximum readability"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Sample text at the size
        Text(
            text = "Aa",
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = (24 * fontSize.scaleFactor).sp
            ),
            color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
