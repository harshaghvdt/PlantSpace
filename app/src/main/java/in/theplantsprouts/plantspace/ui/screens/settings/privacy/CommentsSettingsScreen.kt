package `in`.theplantsprouts.plantspace.ui.screens.settings.privacy

import androidx.compose.foundation.background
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
import `in`.theplantsprouts.plantspace.ui.screens.settings.SettingsTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSettingsScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var allowComments by remember { mutableStateOf(true) }
    var commentPermission by remember { mutableStateOf("EVERYONE") }
    var allowMentions by remember { mutableStateOf(true) }
    var mentionPermission by remember { mutableStateOf("EVERYONE") }
    var filterOffensiveComments by remember { mutableStateOf(true) }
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
                
                allowComments = doc.getBoolean("allowComments") ?: true
                commentPermission = doc.getString("commentPermission") ?: "EVERYONE"
                allowMentions = doc.getBoolean("allowMentions") ?: true
                mentionPermission = doc.getString("mentionPermission") ?: "EVERYONE"
                filterOffensiveComments = doc.getBoolean("filterOffensiveComments") ?: true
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
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(userId)
                        .update(
                            mapOf(
                                "allowComments" to allowComments,
                                "commentPermission" to commentPermission,
                                "allowMentions" to allowMentions,
                                "mentionPermission" to mentionPermission,
                                "filterOffensiveComments" to filterOffensiveComments
                            )
                        )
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
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 100.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Control who can comment on and mention you in posts",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Comments Section
                Text(
                    text = "Comments",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Allow Comments",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "People can comment on your posts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = allowComments,
                                onCheckedChange = { allowComments = it }
                            )
                        }
                    }
                }
                
                if (allowComments) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                text = "Who can comment",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(16.dp)
                            )
                            
                            Divider()
                            
                            listOf(
                                "EVERYONE" to "Everyone",
                                "FOLLOWERS" to "Followers",
                                "MENTIONED" to "People you mention"
                            ).forEachIndexed { index, (value, label) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = commentPermission == value,
                                        onClick = { commentPermission = value }
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                                }
                                
                                if (index < 2) {
                                    Divider()
                                }
                            }
                        }
                    }
                }
                
                Divider()
                
                // Mentions Section
                Text(
                    text = "Mentions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Allow Mentions",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "People can mention you in posts and comments",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = allowMentions,
                                onCheckedChange = { allowMentions = it }
                            )
                        }
                    }
                }
                
                if (allowMentions) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                text = "Who can mention you",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(16.dp)
                            )
                            
                            Divider()
                            
                            listOf(
                                "EVERYONE" to "Everyone",
                                "FOLLOWERS" to "Followers",
                                "NOBODY" to "Nobody"
                            ).forEachIndexed { index, (value, label) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = mentionPermission == value,
                                        onClick = { mentionPermission = value }
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                                }
                                
                                if (index < 2) {
                                    Divider()
                                }
                            }
                        }
                    }
                }
                
                Divider()
                
                // Moderation Section
                Text(
                    text = "Moderation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Filter Offensive Comments",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Hide comments that may be offensive",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = filterOffensiveComments,
                                onCheckedChange = { filterOffensiveComments = it }
                            )
                        }
                    }
                }
                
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
                                text = "About Comment Settings",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "You can always delete or hide individual comments from your posts. " +
                                        "These settings help you control who can interact with your content.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        
        SettingsTopBar(
            title = "Comments & Mentions",
            onBackClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.TopCenter),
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
        
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
