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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

data class AccountStatus(
    val isVerified: Boolean = false,
    val isPremium: Boolean = false,
    val accountCreated: Long = 0,
    val emailVerified: Boolean = false,
    val phoneVerified: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountStatusScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var accountStatus by remember { mutableStateOf<AccountStatus?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showVerifyEmailDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val doc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(user.uid)
                    .get()
                    .await()
                
                accountStatus = AccountStatus(
                    isVerified = doc.getBoolean("verified") ?: false,
                    isPremium = doc.getBoolean("premium") ?: false,
                    accountCreated = doc.getLong("createdAt") ?: 0,
                    emailVerified = user.isEmailVerified,
                    phoneVerified = doc.getBoolean("phoneVerified") ?: false
                )
            }
        } catch (e: Exception) {
            // Handle error
        } finally {
            isLoading = false
        }
    }
    
    fun sendVerificationEmail() {
        scope.launch {
            try {
                val user = FirebaseAuth.getInstance().currentUser
                user?.sendEmailVerification()?.await()
                snackbarHostState.showSnackbar(
                    message = "Verification email sent! Please check your inbox.",
                    duration = SnackbarDuration.Long
                )
                showVerifyEmailDialog = false
            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    message = "Failed to send verification email: ${e.message}",
                    duration = SnackbarDuration.Long
                )
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account Status") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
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
            accountStatus?.let { status ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Account Status Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (status.isVerified) 
                                MaterialTheme.colorScheme.primaryContainer 
                            else 
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (status.isVerified) 
                                    Icons.Default.Verified 
                                else 
                                    Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = if (status.isVerified) 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (status.isVerified) "Verified Account" else "Standard Account",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (status.isVerified) 
                                        "Your account is verified ✓" 
                                    else 
                                        "Complete verification to unlock features",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    
                    // Premium Status
                    if (status.isPremium) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Stars,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Premium Member",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Access to all premium features",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                    
                    // Verification Status
                    Text(
                        text = "Verification Status",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VerificationStatusItem(
                                title = "Email Verification",
                                isVerified = status.emailVerified,
                                onAction = if (!status.emailVerified) {
                                    { showVerifyEmailDialog = true }
                                } else null
                            )
                            
                            Divider()
                            
                            VerificationStatusItem(
                                title = "Phone Verification",
                                isVerified = status.phoneVerified,
                                onAction = if (!status.phoneVerified) {
                                    { /* Navigate to phone verification */ }
                                } else null
                            )
                            
                            Divider()
                            
                            VerificationStatusItem(
                                title = "Account Verification",
                                isVerified = status.isVerified,
                                onAction = if (!status.isVerified && status.emailVerified) {
                                    { /* Request verification */ }
                                } else null
                            )
                        }
                    }
                    
                    // Account Info
                    Text(
                        text = "Account Information",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InfoItem(
                                icon = Icons.Default.CalendarToday,
                                label = "Member Since",
                                value = formatDate(status.accountCreated)
                            )
                            
                            Divider()
                            
                            InfoItem(
                                icon = Icons.Default.Email,
                                label = "Email",
                                value = FirebaseAuth.getInstance().currentUser?.email ?: "Not set"
                            )
                            
                            Divider()
                            
                            InfoItem(
                                icon = Icons.Default.Shield,
                                label = "Account Type",
                                value = if (status.isPremium) "Premium" else "Standard"
                            )
                        }
                    }
                    
                    // Benefits of Verification
                    if (!status.isVerified) {
                        Text(
                            text = "Benefits of Verification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BenefitItem("✓ Verified badge on your profile")
                                BenefitItem("✓ Increased trust from other users")
                                BenefitItem("✓ Priority support")
                                BenefitItem("✓ Access to exclusive features")
                                BenefitItem("✓ Higher visibility in search")
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Verify Email Dialog
    if (showVerifyEmailDialog) {
        AlertDialog(
            onDismissRequest = { showVerifyEmailDialog = false },
            icon = { Icon(Icons.Default.Email, contentDescription = null) },
            title = { Text("Verify Email") },
            text = { 
                Text("We'll send a verification link to ${FirebaseAuth.getInstance().currentUser?.email}. Please click the link to verify your email address.")
            },
            confirmButton = {
                Button(onClick = { sendVerificationEmail() }) {
                    Text("Send Email")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerifyEmailDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun VerificationStatusItem(
    title: String,
    isVerified: Boolean,
    onAction: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isVerified) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (isVerified) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = if (isVerified) "Verified" else "Not verified",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isVerified) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.error
                )
            }
        }
        
        if (onAction != null) {
            TextButton(onClick = onAction) {
                Text("Verify")
            }
        }
    }
}

@Composable
private fun InfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun BenefitItem(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun formatDate(timestamp: Long): String {
    if (timestamp == 0L) return "Unknown"
    val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
