package `in`.theplantsprouts.plantspace.ui.screens.settings.data

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataExportScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var includeProfile by remember { mutableStateOf(true) }
    var includePosts by remember { mutableStateOf(true) }
    var includeComments by remember { mutableStateOf(true) }
    var includeMessages by remember { mutableStateOf(true) }
    var includeFollowers by remember { mutableStateOf(true) }
    var isRequesting by remember { mutableStateOf(false) }
    
    fun requestDataExport() {
        scope.launch {
            isRequesting = true
            try {
                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId != null) {
                    val requestData = mapOf(
                        "userId" to userId,
                        "email" to (FirebaseAuth.getInstance().currentUser?.email ?: ""),
                        "includeProfile" to includeProfile,
                        "includePosts" to includePosts,
                        "includeComments" to includeComments,
                        "includeMessages" to includeMessages,
                        "includeFollowers" to includeFollowers,
                        "requestedAt" to System.currentTimeMillis(),
                        "status" to "PENDING"
                    )
                    
                    FirebaseFirestore.getInstance()
                        .collection("dataExportRequests")
                        .add(requestData)
                        .await()
                    
                    snackbarHostState.showSnackbar(
                        message = "Data export requested. You'll receive an email with download link within 48 hours.",
                        duration = SnackbarDuration.Long
                    )
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    message = "Failed to request data export: ${e.message}",
                    duration = SnackbarDuration.Long
                )
            } finally {
                isRequesting = false
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Download Your Data") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Export Your Data",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Download a copy of your PlantSpace data",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            // What to Include
            Text(
                text = "What to include",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    DataOption(
                        icon = Icons.Default.Person,
                        title = "Profile Information",
                        description = "Your username, bio, and profile details",
                        checked = includeProfile,
                        onCheckedChange = { includeProfile = it }
                    )
                    Divider()
                    DataOption(
                        icon = Icons.Default.Article,
                        title = "Posts",
                        description = "All your posts and photos",
                        checked = includePosts,
                        onCheckedChange = { includePosts = it }
                    )
                    Divider()
                    DataOption(
                        icon = Icons.Default.Comment,
                        title = "Comments",
                        description = "Your comments on posts",
                        checked = includeComments,
                        onCheckedChange = { includeComments = it }
                    )
                    Divider()
                    DataOption(
                        icon = Icons.Default.Message,
                        title = "Messages",
                        description = "Your conversation history",
                        checked = includeMessages,
                        onCheckedChange = { includeMessages = it }
                    )
                    Divider()
                    DataOption(
                        icon = Icons.Default.People,
                        title = "Followers & Following",
                        description = "Your connections list",
                        checked = includeFollowers,
                        onCheckedChange = { includeFollowers = it }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Request Button
            Button(
                onClick = { requestDataExport() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isRequesting
            ) {
                if (isRequesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Request Data Export")
                }
            }
            
            // Info Cards
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "How it works",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    InfoStep(
                        number = "1",
                        text = "Select the data you want to download"
                    )
                    InfoStep(
                        number = "2",
                        text = "We'll prepare your data (usually within 48 hours)"
                    )
                    InfoStep(
                        number = "3",
                        text = "You'll receive an email with a download link"
                    )
                    InfoStep(
                        number = "4",
                        text = "Download link expires after 7 days"
                    )
                }
            }
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Your Privacy",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your data export will be encrypted and only accessible to you. " +
                                    "The download link will be sent to your registered email address.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DataOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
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
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun InfoStep(number: String, text: String) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
