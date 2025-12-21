package `in`.theplantsprouts.plantspace.ui.screens.settings.account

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import `in`.theplantsprouts.plantspace.ui.navigation.NavigationRoute
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteAccountScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var password by remember { mutableStateOf("") }
    var confirmText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var agreedToTerms by remember { mutableStateOf(false) }
    
    val canDelete = password.isNotBlank() && 
                    confirmText.equals("DELETE", ignoreCase = true) && 
                    agreedToTerms
    
    fun deleteAccount() {
        scope.launch {
            isDeleting = true
            try {
                val user = FirebaseAuth.getInstance().currentUser
                if (user != null && user.email != null) {
                    // Re-authenticate
                    val credential = EmailAuthProvider.getCredential(user.email!!, password)
                    user.reauthenticate(credential).await()
                    
                    // Log deletion request
                    FirebaseFirestore.getInstance()
                        .collection("accountDeletions")
                        .add(mapOf(
                            "userId" to user.uid,
                            "email" to user.email,
                            "reason" to reason,
                            "requestedAt" to System.currentTimeMillis()
                        ))
                        .await()
                    
                    // Mark user as deleted in Firestore
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(user.uid)
                        .update(
                            mapOf(
                                "accountStatus" to "DELETED",
                                "deletedAt" to System.currentTimeMillis(),
                                "deletionReason" to reason
                            )
                        )
                        .await()
                    
                    // Delete auth account
                    user.delete().await()
                    
                    // Navigate to auth
                    navController.navigate(NavigationRoute.AUTH_GRAPH) {
                        popUpTo(NavigationRoute.MAIN_GRAPH) { inclusive = true }
                    }
                } else {
                    snackbarHostState.showSnackbar(
                        message = "User not logged in",
                        duration = SnackbarDuration.Short
                    )
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    message = when {
                        e.message?.contains("password is invalid") == true -> "Incorrect password"
                        else -> "Failed to delete account: ${e.message}"
                    },
                    duration = SnackbarDuration.Long
                )
            } finally {
                isDeleting = false
                showConfirmDialog = false
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Delete Account") },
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
            // Warning Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Permanent Deletion",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "This action cannot be undone!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            // What Will Be Deleted
            Text(
                text = "What will be permanently deleted",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DeletionItem(
                        icon = Icons.Default.Person,
                        text = "Your profile and account information"
                    )
                    DeletionItem(
                        icon = Icons.Default.Article,
                        text = "All your posts, photos, and videos"
                    )
                    DeletionItem(
                        icon = Icons.Default.Comment,
                        text = "All your comments and likes"
                    )
                    DeletionItem(
                        icon = Icons.Default.Message,
                        text = "All your messages and conversations"
                    )
                    DeletionItem(
                        icon = Icons.Default.People,
                        text = "Your followers and following connections"
                    )
                    DeletionItem(
                        icon = Icons.Default.Bookmark,
                        text = "Your saved posts and bookmarks"
                    )
                }
            }
            
            Divider()
            
            // Alternatives
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Consider These Alternatives",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Text(
                        text = "• Temporarily deactivate your account instead\n" +
                                "• Download your data before deleting\n" +
                                "• Take a break and come back later",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
            
            Divider()
            
            // Reason
            Text(
                text = "Why are you leaving? (optional)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Reason") },
                placeholder = { Text("Your feedback helps us improve...") },
                minLines = 3,
                maxLines = 5
            )
            
            // Password Confirmation
            Text(
                text = "Confirm deletion",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
            )
            
            OutlinedTextField(
                value = confirmText,
                onValueChange = { confirmText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Type DELETE to confirm") },
                supportingText = { Text("Type the word DELETE in capital letters") },
                isError = confirmText.isNotEmpty() && !confirmText.equals("DELETE", ignoreCase = true)
            )
            
            // Agreement Checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = agreedToTerms,
                    onCheckedChange = { agreedToTerms = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "I understand this action is permanent and cannot be undone",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Delete Button
            Button(
                onClick = { showConfirmDialog = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = canDelete && !isDeleting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Permanently Delete Account")
            }
        }
    }
    
    // Final Confirmation Dialog
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null) },
            title = { Text("Final Warning") },
            text = { 
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This is your last chance to change your mind!")
                    Text(
                        "Once deleted, your account and all data will be permanently removed.",
                        fontWeight = FontWeight.Bold
                    )
                    Text("This action CANNOT be undone.")
                }
            },
            confirmButton = {
                Button(
                    onClick = { deleteAccount() },
                    enabled = !isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        Text("Delete Forever")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DeletionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
