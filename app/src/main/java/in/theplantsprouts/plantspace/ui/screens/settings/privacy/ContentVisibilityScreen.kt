package `in`.theplantsprouts.plantspace.ui.screens.settings.privacy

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

data class ContentVisibilitySettings(
    val postsVisibility: String = "PUBLIC",
    val followersVisibility: String = "PUBLIC",
    val followingVisibility: String = "PUBLIC",
    val gardenVisibility: String = "PUBLIC",
    val activityVisibility: String = "FOLLOWERS"
)

enum class VisibilityOption(val label: String) {
    PUBLIC("Everyone"),
    FOLLOWERS("Followers"),
    PRIVATE("Only Me")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentVisibilityScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var postsVisibility by remember { mutableStateOf("PUBLIC") }
    var followersVisibility by remember { mutableStateOf("PUBLIC") }
    var followingVisibility by remember { mutableStateOf("PUBLIC") }
    var gardenVisibility by remember { mutableStateOf("PUBLIC") }
    var activityVisibility by remember { mutableStateOf("FOLLOWERS") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        try {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                val doc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)
                    .get()
                    .await()
                
                val settings = doc.get("contentVisibility") as? Map<*, *>
                postsVisibility = settings?.get("posts") as? String ?: "PUBLIC"
                followersVisibility = settings?.get("followers") as? String ?: "PUBLIC"
                followingVisibility = settings?.get("following") as? String ?: "PUBLIC"
                gardenVisibility = settings?.get("garden") as? String ?: "PUBLIC"
                activityVisibility = settings?.get("activity") as? String ?: "FOLLOWERS"
            }
        } catch (e: Exception) {
            // Handle error
        } finally {
            isLoading = false
        }
    }
    
    fun saveSettings() {
        scope.launch {
            isSaving = true
            try {
                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId != null) {
                    val settings = mapOf(
                        "posts" to postsVisibility,
                        "followers" to followersVisibility,
                        "following" to followingVisibility,
                        "garden" to gardenVisibility,
                        "activity" to activityVisibility
                    )
                    
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(userId)
                        .update("contentVisibility", settings)
                        .await()
                    
                    snackbarHostState.showSnackbar(
                        message = "Settings saved successfully",
                        duration = SnackbarDuration.Short
                    )
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    message = "Failed to save settings: ${e.message}",
                    duration = SnackbarDuration.Long
                )
            } finally {
                isSaving = false
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Content Visibility") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { saveSettings() },
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Text("Save")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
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
                Text(
                    text = "Control who can see your content and activities",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Posts Visibility
                VisibilitySection(
                    title = "Posts",
                    icon = Icons.Default.Article,
                    description = "Who can see your posts",
                    selectedOption = postsVisibility,
                    onOptionSelected = { postsVisibility = it }
                )
                
                // Followers Visibility
                VisibilitySection(
                    title = "Followers List",
                    icon = Icons.Default.People,
                    description = "Who can see who follows you",
                    selectedOption = followersVisibility,
                    onOptionSelected = { followersVisibility = it }
                )
                
                // Following Visibility
                VisibilitySection(
                    title = "Following List",
                    icon = Icons.Default.PersonAdd,
                    description = "Who can see who you follow",
                    selectedOption = followingVisibility,
                    onOptionSelected = { followingVisibility = it }
                )
                
                // Garden Visibility
                VisibilitySection(
                    title = "Garden",
                    icon = Icons.Default.Yard,
                    description = "Who can see your plant collection",
                    selectedOption = gardenVisibility,
                    onOptionSelected = { gardenVisibility = it }
                )
                
                // Activity Visibility
                VisibilitySection(
                    title = "Activity",
                    icon = Icons.Default.FavoriteBorder,
                    description = "Who can see your likes and comments",
                    selectedOption = activityVisibility,
                    onOptionSelected = { activityVisibility = it }
                )
                
                // Info Card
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
                                text = "About Content Visibility",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Everyone: Visible to all PlantSpace users\n" +
                                        "• Followers: Only visible to your followers\n" +
                                        "• Only Me: Only visible to you",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisibilitySection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column {
                VisibilityOption.values().forEachIndexed { index, option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedOption == option.name,
                            onClick = { onOptionSelected(option.name) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    
                    if (index < VisibilityOption.values().size - 1) {
                        Divider()
                    }
                }
            }
        }
    }
}
