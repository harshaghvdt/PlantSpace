package `in`.theplantsprouts.plantspace.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.components.PlantButton
import `in`.theplantsprouts.plantspace.ui.navigation.NavigationRoute
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

/**
 * Email Verification Screen
 * Sends verification email and prompts user to verify
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailVerificationScreen(
    navController: NavController,
    email: String,
    viewModel: AuthViewModel = viewModel()
) {
    var isVerificationSent by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var canResend by remember { mutableStateOf(true) }
    var resendCountdown by remember { mutableStateOf(0) }
    
    // Countdown timer for resend button
    LaunchedEffect(resendCountdown) {
        if (resendCountdown > 0) {
            delay(1000)
            resendCountdown--
            if (resendCountdown == 0) {
                canResend = true
            }
        }
    }
    
    // Auto-check verification status periodically
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000) // Check every 3 seconds
            if (viewModel.checkEmailVerified()) {
                // Email is verified, navigate to profile setup
                navController.navigate(Screen.ProfileSetup.route) {
                    popUpTo(Screen.EmailVerification.route) { inclusive = true }
                }
                break
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verify Your Email") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Icon
            Icon(
                imageVector = if (isVerificationSent) Icons.Default.MarkEmailRead else Icons.Default.Email,
                contentDescription = "Email Verification",
                modifier = Modifier.size(120.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Title
            Text(
                text = if (isVerificationSent) "Check Your Email!" else "Verify Your Email",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Description
            Text(
                text = if (isVerificationSent) {
                    "We've sent a verification link to:\n\n$email\n\nPlease check your inbox and click the link to verify your email address."
                } else {
                    "To ensure the security of your account, we need to verify your email address."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Error message
            if (showError) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Send/Resend button
            PlantButton(
                text = if (isVerificationSent) {
                    if (canResend) "Resend Verification Email" else "Resend in ${resendCountdown}s"
                } else {
                    "Send Verification Email"
                },
                onClick = {
                    showError = false
                    viewModel.sendEmailVerification { success, message ->
                        if (success) {
                            isVerificationSent = true
                            canResend = false
                            resendCountdown = 60
                        } else {
                            showError = true
                            errorMessage = message
                        }
                    }
                },
                enabled = canResend,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Check verification status button
            if (isVerificationSent) {
                OutlinedButton(
                    onClick = {
                        isChecking = true
                        if (viewModel.checkEmailVerified()) {
                            navController.navigate(Screen.ProfileSetup.route) {
                                popUpTo(Screen.EmailVerification.route) { inclusive = true }
                            }
                        } else {
                            showError = true
                            errorMessage = "Email not verified yet. Please check your inbox and click the verification link."
                        }
                        isChecking = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isChecking
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isChecking) "Checking..." else "I've Verified My Email")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "💡 Didn't receive the email?",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "• Check your spam/junk folder\n• Make sure you entered the correct email\n• Wait a few minutes and try again",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Skip for now (not recommended)
            TextButton(
                onClick = {
                    navController.navigate(Screen.ProfileSetup.route) {
                        popUpTo(Screen.EmailVerification.route) { inclusive = true }
                    }
                }
            ) {
                Text("Skip for now (not recommended)")
            }
        }
    }
}
