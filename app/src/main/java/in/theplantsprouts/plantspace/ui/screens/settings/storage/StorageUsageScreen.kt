package `in`.theplantsprouts.plantspace.ui.screens.settings.storage

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.viewmodel.DataStorageViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.DataStorageViewModelFactory

/**
 * Storage Usage Screen - View and manage app storage
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageUsageScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: DataStorageViewModel = viewModel(
        factory = DataStorageViewModelFactory(context)
    )
    
    val breakdown by viewModel.storageBreakdown.collectAsState()
    var showClearDialog by remember { mutableStateOf<String?>(null) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Storage Usage") },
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
            // Total storage card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "${breakdown.total} MB",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Total Storage Used",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            
            // Storage breakdown
            item {
                Text(
                    text = "Storage Breakdown",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Cache
            item {
                StorageItemCard(
                    icon = Icons.Default.Cached,
                    title = "Cache",
                    subtitle = "Temporary files and data",
                    size = breakdown.cache,
                    total = breakdown.total,
                    color = MaterialTheme.colorScheme.primary,
                    onClearClick = { showClearDialog = "cache" }
                )
            }
            
            // Images
            item {
                StorageItemCard(
                    icon = Icons.Default.Image,
                    title = "Images",
                    subtitle = "Downloaded and cached images",
                    size = breakdown.images,
                    total = breakdown.total,
                    color = MaterialTheme.colorScheme.secondary,
                    onClearClick = if (breakdown.images > 0) {
                        { showClearDialog = "images" }
                    } else null
                )
            }
            
            // Videos
            item {
                StorageItemCard(
                    icon = Icons.Default.VideoLibrary,
                    title = "Videos",
                    subtitle = "Downloaded and cached videos",
                    size = breakdown.videos,
                    total = breakdown.total,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClearClick = if (breakdown.videos > 0) {
                        { showClearDialog = "videos" }
                    } else null
                )
            }
            
            // Messages
            item {
                StorageItemCard(
                    icon = Icons.Default.Message,
                    title = "Messages",
                    subtitle = "Chat messages and media",
                    size = breakdown.messages,
                    total = breakdown.total,
                    color = MaterialTheme.colorScheme.error,
                    onClearClick = null // Don't allow clearing messages from here
                )
            }
            
            // Clear all button
            if (breakdown.total > 0) {
                item {
                    Button(
                        onClick = { showClearDialog = "all" },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear All Data")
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
                            text = "Clearing cache will free up space but may slow down the app temporarily as it rebuilds.",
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
    
    // Clear confirmation dialog
    showClearDialog?.let { type ->
        AlertDialog(
            onDismissRequest = { showClearDialog = null },
            icon = {
                Icon(Icons.Default.Delete, contentDescription = null)
            },
            title = {
                Text(
                    when (type) {
                        "cache" -> "Clear Cache?"
                        "images" -> "Clear Images?"
                        "videos" -> "Clear Videos?"
                        "all" -> "Clear All Data?"
                        else -> "Clear Data?"
                    }
                )
            },
            text = {
                Text(
                    when (type) {
                        "cache" -> "This will remove ${breakdown.cache} MB of cached data. The app may run slower temporarily."
                        "images" -> "This will remove ${breakdown.images} MB of image cache. Images will be re-downloaded when needed."
                        "videos" -> "This will remove ${breakdown.videos} MB of video cache. Videos will be re-downloaded when needed."
                        "all" -> "This will remove all ${breakdown.total} MB of cached data. The app may run slower temporarily."
                        else -> "Are you sure?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (type) {
                            "cache" -> viewModel.clearCache()
                            "images" -> viewModel.clearImages()
                            "videos" -> viewModel.clearVideos()
                            "all" -> viewModel.clearCache()
                        }
                        showClearDialog = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StorageItemCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    size: Long,
    total: Long,
    color: androidx.compose.ui.graphics.Color,
    onClearClick: (() -> Unit)?
) {
    val percentage = if (total > 0) (size.toFloat() / total.toFloat()) else 0f
    val animatedPercentage by animateFloatAsState(targetValue = percentage, label = "percentage")
    
    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$size MB",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = color
                    )
                    if (onClearClick != null) {
                        TextButton(
                            onClick = onClearClick,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Clear", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                LinearProgressIndicator(
                    progress = { animatedPercentage },
                    modifier = Modifier.fillMaxSize(),
                    color = color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            
            Text(
                text = "${(percentage * 100).toInt()}% of total",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
