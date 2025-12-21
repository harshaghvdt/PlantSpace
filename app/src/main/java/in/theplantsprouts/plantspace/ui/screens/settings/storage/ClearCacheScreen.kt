package `in`.theplantsprouts.plantspace.ui.screens.settings.storage

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClearCacheScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var cacheSize by remember { mutableStateOf(0L) }
    var imageCache by remember { mutableStateOf(0L) }
    var videoCache by remember { mutableStateOf(0L) }
    var otherCache by remember { mutableStateOf(0L) }
    var isCalculating by remember { mutableStateOf(true) }
    var isClearing by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var clearType by remember { mutableStateOf("") }
    
    fun calculateCacheSize() {
        scope.launch {
            isCalculating = true
            try {
                val cacheDir = context.cacheDir
                imageCache = calculateDirectorySize(File(cacheDir, "images"))
                videoCache = calculateDirectorySize(File(cacheDir, "videos"))
                otherCache = calculateDirectorySize(cacheDir) - imageCache - videoCache
                cacheSize = imageCache + videoCache + otherCache
            } catch (e: Exception) {
                // Handle error
            } finally {
                isCalculating = false
            }
        }
    }
    
    fun clearCache(type: String) {
        scope.launch {
            isClearing = true
            try {
                val cacheDir = context.cacheDir
                when (type) {
                    "ALL" -> {
                        cacheDir.deleteRecursively()
                        cacheDir.mkdirs()
                        imageCache = 0
                        videoCache = 0
                        otherCache = 0
                        cacheSize = 0
                    }
                    "IMAGES" -> {
                        File(cacheDir, "images").deleteRecursively()
                        imageCache = 0
                        cacheSize = videoCache + otherCache
                    }
                    "VIDEOS" -> {
                        File(cacheDir, "videos").deleteRecursively()
                        videoCache = 0
                        cacheSize = imageCache + otherCache
                    }
                }
                
                snackbarHostState.showSnackbar(
                    message = "Cache cleared successfully",
                    duration = SnackbarDuration.Short
                )
            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    message = "Failed to clear cache: ${e.message}",
                    duration = SnackbarDuration.Long
                )
            } finally {
                isClearing = false
                showClearDialog = false
            }
        }
    }
    
    LaunchedEffect(Unit) {
        calculateCacheSize()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clear Cache") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { calculateCacheSize() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (isCalculating) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Calculating cache size...")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Total Cache Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = formatSize(cacheSize),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Total Cache Size",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                
                // Cache Breakdown
                Text(
                    text = "Cache Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        CacheItem(
                            icon = Icons.Default.Image,
                            title = "Image Cache",
                            size = formatSize(imageCache),
                            onClear = {
                                clearType = "IMAGES"
                                showClearDialog = true
                            },
                            enabled = imageCache > 0
                        )
                        Divider()
                        CacheItem(
                            icon = Icons.Default.VideoLibrary,
                            title = "Video Cache",
                            size = formatSize(videoCache),
                            onClear = {
                                clearType = "VIDEOS"
                                showClearDialog = true
                            },
                            enabled = videoCache > 0
                        )
                        Divider()
                        CacheItem(
                            icon = Icons.Default.FolderOpen,
                            title = "Other Cache",
                            size = formatSize(otherCache),
                            onClear = null,
                            enabled = false
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Clear All Button
                Button(
                    onClick = {
                        clearType = "ALL"
                        showClearDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = cacheSize > 0 && !isClearing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear All Cache")
                }
                
                // Info Cards
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "About Cache",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Cache helps the app load faster by storing temporary files. " +
                                        "Clearing cache won't delete your posts or messages, but may " +
                                        "temporarily slow down the app until new cache is built.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Clear Confirmation Dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            icon = { Icon(Icons.Default.DeleteForever, contentDescription = null) },
            title = { Text("Clear Cache?") },
            text = { 
                Text(
                    when (clearType) {
                        "ALL" -> "This will clear all cached data (${formatSize(cacheSize)}). The app may be slower until cache is rebuilt."
                        "IMAGES" -> "This will clear all cached images (${formatSize(imageCache)})."
                        "VIDEOS" -> "This will clear all cached videos (${formatSize(videoCache)})."
                        else -> "Are you sure?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = { clearCache(clearType) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    if (isClearing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        Text("Clear")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CacheItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    size: String,
    onClear: (() -> Unit)?,
    enabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = size,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        if (onClear != null) {
            TextButton(
                onClick = onClear,
                enabled = enabled
            ) {
                Text("Clear")
            }
        }
    }
}

private fun calculateDirectorySize(dir: File): Long {
    if (!dir.exists()) return 0L
    
    var size = 0L
    dir.listFiles()?.forEach { file ->
        size += if (file.isDirectory) {
            calculateDirectorySize(file)
        } else {
            file.length()
        }
    }
    return size
}

private fun formatSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format("%.2f KB", bytes / 1024.0)
        bytes < 1024 * 1024 * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
        else -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    }
}
