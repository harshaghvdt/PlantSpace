package `in`.theplantsprouts.plantspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.material.icons.filled.Eco
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.navigation.compose.rememberNavController
import `in`.theplantsprouts.plantspace.data.preferences.DarkMode
import `in`.theplantsprouts.plantspace.ui.navigation.NavigationRoute
import `in`.theplantsprouts.plantspace.ui.navigation.PlantSpaceNavGraph
import `in`.theplantsprouts.plantspace.ui.theme.PlantspaceTheme
import `in`.theplantsprouts.plantspace.ui.viewmodel.AuthState
import `in`.theplantsprouts.plantspace.ui.viewmodel.AuthViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.ThemeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Firebase services
        `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig.initialize()
        
        // Initialize Encryption Service (Generate/Load Keys)
        lifecycleScope.launch {
            try {
                val encryptionService = `in`.theplantsprouts.plantspace.data.encryption.EncryptionService(applicationContext)
                encryptionService.initialize()
                android.util.Log.d("PlantSpace", "Encryption Service Initialized")
            } catch (e: Exception) {
                android.util.Log.e("PlantSpace", "Failed to initialize Encryption Service: ${e.message}")
            }
        }
        
        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val authViewModel: AuthViewModel = viewModel()
            val darkMode by themeViewModel.darkMode.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val authState by authViewModel.authState.collectAsState()
            
            // Determine if dark theme should be used
            val useDarkTheme = when (darkMode) {
                DarkMode.LIGHT -> false
                DarkMode.DARK -> true
                DarkMode.SYSTEM -> systemDark
            }
            
            PlantspaceTheme(
                darkTheme = useDarkTheme,
                dynamicColor = true // Enable dynamic Material You colors
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (val state = authState) {
                        is AuthState.Initial, AuthState.Loading -> {
                            // Show loading screen
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                androidx.compose.foundation.layout.Column(
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                                ) {
                                    androidx.compose.material3.Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Eco,
                                        contentDescription = "Loading",
                                        modifier = Modifier.size(80.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                                    androidx.compose.material3.CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        else -> {
                            val startDest = if (state is AuthState.Authenticated) {
                                NavigationRoute.MAIN_GRAPH
                            } else {
                                NavigationRoute.AUTH_GRAPH
                            }
                            
                            val navController = rememberNavController()
                            PlantSpaceNavGraph(
                                navController = navController,
                                startDestination = startDest
                            )
                        }
                    }
                }
            }
        }
    }
}