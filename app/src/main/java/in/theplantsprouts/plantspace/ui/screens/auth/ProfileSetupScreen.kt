package `in`.theplantsprouts.plantspace.ui.screens.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import `in`.theplantsprouts.plantspace.data.firebase.FirebaseConfig
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.ui.components.PlantButton
import `in`.theplantsprouts.plantspace.ui.components.PlantTextField
import `in`.theplantsprouts.plantspace.ui.navigation.NavigationRoute
import `in`.theplantsprouts.plantspace.ui.viewmodel.SearchViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.UserViewModel

/**
 * Profile Setup Screen - Complete account setup after registration
 * Collects: Bio, Location, Plants Grown, Plants Liked, Interests
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    navController: NavController,
    userViewModel: UserViewModel = viewModel(),
    searchViewModel: SearchViewModel = viewModel()
) {
    var bio by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var plantsGrownInput by remember { mutableStateOf("") }
    var plantsLikedInput by remember { mutableStateOf("") }
    var interestsInput by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val plantsGrown = remember { mutableStateListOf<String>() }
    val plantsLiked = remember { mutableStateListOf<String>() }
    val interests = remember { mutableStateListOf<String>() }
    
    val updateState by userViewModel.updateState.collectAsState()
    val plantSuggestions by searchViewModel.plantSuggestions.collectAsState()
    
    val currentUserId = FirebaseConfig.currentUserId
    
    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }
    
    // Handle profile update completion
    LaunchedEffect(updateState) {
        when (updateState) {
            is Result.Success -> {
                // Navigate to main app
                navController.navigate(NavigationRoute.MAIN_GRAPH) {
                    popUpTo(NavigationRoute.AUTH_GRAPH) { inclusive = true }
                }
            }
            is Result.Error -> {
                showError = true
                errorMessage = (updateState as Result.Error).exception.message ?: "Failed to update profile"
                userViewModel.resetUpdateState()
            }
            else -> { /* Loading or Initial */ }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Complete Your Profile") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    TextButton(
                        onClick = {
                            // Skip profile setup
                            navController.navigate(NavigationRoute.MAIN_GRAPH) {
                                popUpTo(NavigationRoute.AUTH_GRAPH) { inclusive = true }
                            }
                        }
                    ) {
                        Text("Skip")
                    }
                }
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
            Text(
                text = "Tell us about yourself",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Help others get to know you better",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Profile Picture Section
            Card(
                modifier = Modifier
                    .size(120.dp)
                    .clickable { photoPickerLauncher.launch("image/*") },
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TextButton(onClick = { photoPickerLauncher.launch("image/*") }) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (selectedImageUri != null) "Change Profile Picture" else "Add Profile Picture")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Bio
            PlantTextField(
                value = bio,
                onValueChange = { if (it.length <= 150) bio = it },
                label = "Bio",
                placeholder = "Tell us about your plant journey...",
                leadingIcon = Icons.Default.Info,
                maxLines = 3,
                supportingText = "${bio.length}/150",
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Location
            PlantTextField(
                value = location,
                onValueChange = { location = it },
                label = "Location",
                placeholder = "City, Country",
                leadingIcon = Icons.Default.LocationOn,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Website (optional)
            PlantTextField(
                value = website,
                onValueChange = { website = it },
                label = "Website (Optional)",
                placeholder = "https://yourwebsite.com",
                leadingIcon = Icons.Default.Link,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Plants Grown Section
            Text(
                text = "Plants You Grow",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlantTextField(
                    value = plantsGrownInput,
                    onValueChange = { 
                        plantsGrownInput = it
                        if (it.isNotBlank()) {
                            searchViewModel.searchPlants(it)
                        }
                    },
                    label = "Add Plant",
                    placeholder = "e.g., Monstera",
                    leadingIcon = Icons.Default.Yard,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(
                    onClick = {
                        if (plantsGrownInput.isNotBlank()) {
                            plantsGrown.add(plantsGrownInput.trim())
                            plantsGrownInput = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, "Add")
                }
            }
            
            // Show plant suggestions
            if (plantsGrownInput.isNotBlank() && plantSuggestions is Result.Success) {
                val suggestions = (plantSuggestions as Result.Success<List<String>>).data
                if (suggestions.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            suggestions.take(5).forEach { plant ->
                                TextButton(
                                    onClick = {
                                        plantsGrown.add(plant)
                                        plantsGrownInput = ""
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(plant, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
            
            // Display added plants
            if (plantsGrown.isNotEmpty()) {
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    plantsGrown.forEach { plant ->
                        AssistChip(
                            onClick = { plantsGrown.remove(plant) },
                            label = { Text(plant) },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Plants Liked Section
            Text(
                text = "Plants You'd Like to Grow",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlantTextField(
                    value = plantsLikedInput,
                    onValueChange = { plantsLikedInput = it },
                    label = "Add Plant",
                    placeholder = "e.g., Fiddle Leaf Fig",
                    leadingIcon = Icons.Default.FavoriteBorder,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(
                    onClick = {
                        if (plantsLikedInput.isNotBlank()) {
                            plantsLiked.add(plantsLikedInput.trim())
                            plantsLikedInput = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, "Add")
                }
            }
            
            // Display liked plants
            if (plantsLiked.isNotEmpty()) {
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    plantsLiked.forEach { plant ->
                        AssistChip(
                            onClick = { plantsLiked.remove(plant) },
                            label = { Text(plant) },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Interests
            Text(
                text = "Your Interests",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlantTextField(
                    value = interestsInput,
                    onValueChange = { interestsInput = it },
                    label = "Add Interest",
                    placeholder = "e.g., Indoor Gardening",
                    leadingIcon = Icons.Default.Category,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(
                    onClick = {
                        if (interestsInput.isNotBlank()) {
                            interests.add(interestsInput.trim())
                            interestsInput = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Add, "Add")
                }
            }
            
            // Display interests
            if (interests.isNotEmpty()) {
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    interests.forEach { interest ->
                        AssistChip(
                            onClick = { interests.remove(interest) },
                            label = { Text(interest) },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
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
            
            // Complete Profile Button
            PlantButton(
                text = if (updateState is Result.Loading) "Saving..." else "Complete Profile",
                onClick = {
                    if (currentUserId != null) {
                        showError = false
                        userViewModel.updateProfile(
                            userId = currentUserId,
                            bio = bio.ifBlank { null },
                            location = location.ifBlank { null },
                            website = website.ifBlank { null },
                            plantsGrown = if (plantsGrown.isNotEmpty()) plantsGrown.toList() else null,
                            plantsLiked = if (plantsLiked.isNotEmpty()) plantsLiked.toList() else null,
                            interests = if (interests.isNotEmpty()) interests.toList() else null,
                            profileImageUrl = selectedImageUri?.toString(),
                            markProfileComplete = true
                        )
                    } else {
                        showError = true
                        errorMessage = "Session expired. Please login again."
                    }
                },
                enabled = updateState !is Result.Loading && currentUserId != null,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
