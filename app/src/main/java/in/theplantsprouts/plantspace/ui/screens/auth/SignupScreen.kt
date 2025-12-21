package `in`.theplantsprouts.plantspace.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.ui.components.PlantButton
import `in`.theplantsprouts.plantspace.ui.components.PlantPasswordTextField
import `in`.theplantsprouts.plantspace.ui.components.PlantTextField
import `in`.theplantsprouts.plantspace.ui.components.PlantTextButton
import `in`.theplantsprouts.plantspace.ui.navigation.NavigationRoute
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.AuthState
import `in`.theplantsprouts.plantspace.ui.viewmodel.AuthViewModel

/**
 * Signup Screen with comprehensive form validation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel()
) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    var fullNameError by remember { mutableStateOf("") }
    var usernameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val authState by viewModel.authState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    // Handle authentication state changes
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Authenticated -> {
                // Navigate to main app on successful signup (if email already verified)
                navController.navigate(NavigationRoute.MAIN_GRAPH) {
                    popUpTo(NavigationRoute.AUTH_GRAPH) { inclusive = true }
                }
            }
            is AuthState.NeedsProfileSetup -> {
                // Navigate to email verification screen first
                navController.navigate(Screen.EmailVerification.createRoute(email)) {
                    popUpTo(Screen.Signup.route) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                errorMessage = (authState as AuthState.Error).message
                showError = true
            }
            else -> { /* Do nothing */ }
        }
    }
    
    fun validateFullName(name: String): Boolean {
        return if (name.isEmpty()) {
            fullNameError = "Full name is required"
            false
        } else if (name.length < 2) {
            fullNameError = "Name must be at least 2 characters"
            false
        } else {
            fullNameError = ""
            true
        }
    }
    
    fun validateUsername(username: String): Boolean {
        return if (username.isEmpty()) {
            usernameError = "Username is required"
            false
        } else if (username.length < 3) {
            usernameError = "Username must be at least 3 characters"
            false
        } else if (!username.matches(Regex("^[a-zA-Z0-9_]+$"))) {
            usernameError = "Username can only contain letters, numbers, and underscores"
            false
        } else {
            usernameError = ""
            true
        }
    }
    
    fun validateEmail(email: String): Boolean {
        return if (email.isEmpty()) {
            emailError = "Email is required"
            false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Invalid email format"
            false
        } else {
            emailError = ""
            true
        }
    }
    
    fun validatePassword(password: String): Boolean {
        return if (password.isEmpty()) {
            passwordError = "Password is required"
            false
        } else if (password.length < 8) {
            passwordError = "Password must be at least 8 characters"
            false
        } else if (!password.any { it.isUpperCase() }) {
            passwordError = "Password must contain at least one uppercase letter"
            false
        } else if (!password.any { it.isDigit() }) {
            passwordError = "Password must contain at least one number"
            false
        } else {
            passwordError = ""
            true
        }
    }
    
    fun validateConfirmPassword(confirm: String): Boolean {
        return if (confirm.isEmpty()) {
            confirmPasswordError = "Please confirm your password"
            false
        } else if (confirm != password) {
            confirmPasswordError = "Passwords do not match"
            false
        } else {
            confirmPasswordError = ""
            true
        }
    }
    
    fun handleSignup() {
        val isFullNameValid = validateFullName(fullName)
        val isUsernameValid = validateUsername(username)
        val isEmailValid = validateEmail(email)
        val isPasswordValid = validatePassword(password)
        val isConfirmPasswordValid = validateConfirmPassword(confirmPassword)
        
        if (isFullNameValid && isUsernameValid && isEmailValid && 
            isPasswordValid && isConfirmPasswordValid) {
            showError = false
            viewModel.signUp(email, password, fullName, username)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Account") },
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Join PlantSpace",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Start growing your social garden today",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Full Name
            PlantTextField(
                value = fullName,
                onValueChange = { 
                    fullName = it
                    if (fullNameError.isNotEmpty()) validateFullName(it)
                },
                label = "Full Name",
                placeholder = "John Doe",
                leadingIcon = Icons.Default.Person,
                isError = fullNameError.isNotEmpty(),
                errorMessage = fullNameError,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Username
            PlantTextField(
                value = username,
                onValueChange = { 
                    username = it.lowercase().replace(" ", "")
                    if (usernameError.isNotEmpty()) validateUsername(username)
                },
                label = "Username",
                placeholder = "plantlover123",
                leadingIcon = Icons.Default.AlternateEmail,
                isError = usernameError.isNotEmpty(),
                errorMessage = usernameError,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Email
            PlantTextField(
                value = email,
                onValueChange = { 
                    email = it
                    if (emailError.isNotEmpty()) validateEmail(it)
                },
                label = "Email",
                placeholder = "your.email@example.com",
                leadingIcon = Icons.Default.Email,
                isError = emailError.isNotEmpty(),
                errorMessage = emailError,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Password
            PlantPasswordTextField(
                value = password,
                onValueChange = { 
                    password = it
                    if (passwordError.isNotEmpty()) validatePassword(it)
                    if (confirmPassword.isNotEmpty()) validateConfirmPassword(confirmPassword)
                },
                label = "Password",
                placeholder = "Min. 8 characters",
                leadingIcon = Icons.Default.Lock,
                isError = passwordError.isNotEmpty(),
                errorMessage = passwordError,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Confirm Password
            PlantPasswordTextField(
                value = confirmPassword,
                onValueChange = { 
                    confirmPassword = it
                    if (confirmPasswordError.isNotEmpty()) validateConfirmPassword(it)
                },
                label = "Confirm Password",
                placeholder = "Re-enter your password",
                leadingIcon = Icons.Default.Lock,
                isError = confirmPasswordError.isNotEmpty(),
                errorMessage = confirmPasswordError,
                imeAction = ImeAction.Done,
                onImeAction = { handleSignup() },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Error message
            if (showError) {
                androidx.compose.material3.Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Sign up button
            PlantButton(
                text = if (isLoading) "Creating Account..." else "Create Account",
                onClick = { handleSignup() },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Login link
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PlantTextButton(
                    text = "Login",
                    onClick = { 
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Signup.route) { inclusive = true }
                        }
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
