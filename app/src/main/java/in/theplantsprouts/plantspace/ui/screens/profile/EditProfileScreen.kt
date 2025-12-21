package `in`.theplantsprouts.plantspace.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.model.User
import `in`.theplantsprouts.plantspace.data.util.Result as AppResult
import `in`.theplantsprouts.plantspace.ui.components.PlantTextField
import `in`.theplantsprouts.plantspace.ui.viewmodel.AuthViewModel
import `in`.theplantsprouts.plantspace.ui.viewmodel.UserViewModel
import androidx.compose.material3.CircularProgressIndicator

/**
 * Edit Profile Screen - Edit user profile information
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val updateState by userViewModel.updateState.collectAsState()
    
    // State variables
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") } // Keep for backward compatibility or full string
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    
    // New fields state
    var experienceLevel by remember { mutableStateOf("") }
    var selectedInterests by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedPurpose by remember { mutableStateOf<List<String>>(emptyList()) }
    var plantZoneBadge by remember { mutableStateOf("") }
    var gardenType by remember { mutableStateOf("") }
    var gardeningStyle by remember { mutableStateOf("") }
    var socialLinks by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var website by remember { mutableStateOf("") }
    var plantsGrown by remember { mutableStateOf<List<String>>(emptyList()) }
    var plantsLiked by remember { mutableStateOf<List<String>>(emptyList()) }
    var plantsGrownInput by remember { mutableStateOf("") }
    var plantsLikedInput by remember { mutableStateOf("") }
    
    // Privacy
    var showLocation by remember { mutableStateOf(true) }
    var isPublicProfile by remember { mutableStateOf(true) }
    
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    
    // Image picker launcher
    val imagePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        selectedImageUri = uri
    }
    
    // Initialize fields when currentUser is loaded
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            fullName = user.fullName
            username = user.username
            bio = user.bio
            location = user.location
            city = user.city
            state = user.state
            country = user.country
            email = user.email
            phoneNumber = user.phoneNumber
            experienceLevel = user.experienceLevel
            selectedInterests = user.interests
            selectedPurpose = user.purpose
            plantZoneBadge = user.plantZoneBadge
            gardenType = user.gardenType
            gardeningStyle = user.gardeningStyle
            socialLinks = user.socialLinks
            website = user.website
            plantsGrown = user.plantsGrown
            plantsLiked = user.plantsLiked
            
            // Privacy defaults if not set
            showLocation = user.privacySettings["showLocation"] as? Boolean ?: true
            isPublicProfile = user.privacySettings["isPublic"] as? Boolean ?: true
        }
    }
    
    var fullNameError by remember { mutableStateOf("") }
    var usernameError by remember { mutableStateOf("") }
    
    val canSave = fullName.isNotBlank() && 
                  username.isNotBlank() && 
                  fullNameError.isEmpty() && 
                  usernameError.isEmpty()
    
    // Lists for selection
    val interestOptions = listOf(
        "Indoor plants", "Outdoor plants", "Succulents", "Bonsai", 
        "Hydroponics", "Medicinal plants", "Flowering plants", "Rare species", 
        "Gardening tools/DIY", "Organic farming", "Terrace gardening", 
        "Microgreens", "Aquatic plants"
    )
    
    val experienceOptions = listOf("Beginner", "Intermediate", "Advanced", "Expert")
    
    val purposeOptions = listOf(
        "Learn", "Share", "Showcase my garden", "Ask questions", 
        "Buy/sell plants", "Make gardening friends", "Explore content"
    )
    
    val badgeOptions = listOf(
        "Gardening Enthusiast", "Herb Grower", "Succulent Collector", 
        "Urban Farmer", "Nature Photographer", "Eco Learner"
    )
    
    val gardenTypeOptions = listOf(
        "Balcony garden", "Terrace garden", "Indoor only", 
        "Backyard garden", "No garden yet (beginner)"
    )
    
    val styleOptions = listOf(
        "Organic", "Traditional", "Hydroponic", 
        "Minimalist", "Decorative", "Mixed"
    )

    // Calculate completion percentage
    val completionPercentage = remember(fullName, username, bio, location, experienceLevel, gardenType, selectedInterests) {
        var completed = 0
        var total = 7
        if (fullName.isNotBlank()) completed++
        if (username.isNotBlank()) completed++
        if (bio.isNotBlank()) completed++
        if (location.isNotBlank()) completed++
        if (experienceLevel.isNotBlank()) completed++
        if (gardenType.isNotBlank()) completed++
        if (selectedInterests.isNotEmpty()) completed++
        (completed.toFloat() / total.toFloat())
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (canSave && currentUser != null) {
                                val privacySettings = mapOf(
                                    "showLocation" to showLocation,
                                    "isPublic" to isPublicProfile
                                )
                                
                                // Construct full location string from non-empty parts
                                val locationParts = listOf(city, state, country).filter { it.isNotBlank() }
                                val constructedLocation = locationParts.joinToString(", ")
                                
                                userViewModel.updateProfile(
                                    userId = currentUser!!.id,
                                    fullName = fullName,
                                    username = username,
                                    bio = bio,
                                    location = constructedLocation,
                                    city = city,
                                    state = state,
                                    country = country,
                                    website = website,
                                    phoneNumber = phoneNumber,
                                    experienceLevel = experienceLevel,
                                    interests = selectedInterests,
                                    purpose = selectedPurpose,
                                    plantZoneBadge = plantZoneBadge,
                                    gardenType = gardenType,
                                    gardeningStyle = gardeningStyle,
                                    plantsGrown = plantsGrown,
                                    plantsLiked = plantsLiked,
                                    socialLinks = socialLinks,
                                    privacySettings = privacySettings,
                                    profileImageUrl = selectedImageUri?.toString(),
                                    markProfileComplete = true
                                )
                            }
                        },
                        enabled = canSave
                    ) {
                        Text(
                            text = "Save",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (canSave)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        // Handle save success
        LaunchedEffect(updateState) {
            if (updateState is AppResult.Success) {
                navController.navigateUp()
                userViewModel.resetUpdateState()
            }
        }
        
        if (currentUser == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Completion Meter
                LinearProgressIndicator(
                    progress = { completionPercentage },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                )
                Text(
                    text = "Profile ${(completionPercentage * 100).toInt()}% Complete",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Profile Picture
                Box(
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Surface(
                        modifier = Modifier.size(120.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (selectedImageUri != null) {
                                coil.compose.AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else if (!currentUser?.profileImageUrl.isNullOrBlank()) {
                                coil.compose.AsyncImage(
                                    model = currentUser?.profileImageUrl,
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = fullName.firstOrNull()?.toString() ?: "?",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    
                    // Camera button
                    Surface(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                if (selectedImageUri != null || !currentUser?.profileImageUrl.isNullOrBlank()) {
                    TextButton(onClick = { 
                        selectedImageUri = null 
                        // Logic to remove existing photo would be needed in ViewModel
                    }) {
                        Text("Remove Photo", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Basic Info Section
                SectionHeader("Basic Info")
                
                PlantTextField(
                    value = fullName,
                    onValueChange = { 
                        fullName = it
                        fullNameError = when {
                            it.isBlank() -> "Name is required"
                            it.length < 2 -> "Name is too short"
                            else -> ""
                        }
                    },
                    label = "Full Name",
                    placeholder = "Enter your full name",
                    leadingIcon = Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth(),
                    isError = fullNameError.isNotEmpty(),
                    errorMessage = fullNameError
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                PlantTextField(
                    value = username,
                    onValueChange = { 
                        username = it.replace(" ", "").lowercase()
                        usernameError = when {
                            it.isBlank() -> "Username is required"
                            it.length < 3 -> "Username must be at least 3 characters"
                            else -> ""
                        }
                    },
                    label = "Username",
                    placeholder = "username",
                    leadingIcon = Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth(),
                    isError = usernameError.isNotEmpty(),
                    errorMessage = usernameError
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                PlantTextField(
                    value = email,
                    onValueChange = { },
                    label = "Email",
                    placeholder = "Email address",
                    leadingIcon = Icons.Default.Email,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                PlantTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = "Phone Number (Optional)",
                    placeholder = "+1 234 567 8900",
                    leadingIcon = Icons.Default.Phone,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Phone
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Bio Section
                SectionHeader("Bio & Identity")
                
                PlantTextField(
                    value = bio,
                    onValueChange = { 
                        if (it.length <= 150) {
                            bio = it
                        }
                    },
                    label = "Bio",
                    placeholder = "Tell us about yourself...",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 4
                )
                Text(
                    text = "${bio.length}/150",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                DropdownSelector(
                    label = "PlantZone Badge",
                    options = badgeOptions,
                    selectedOption = plantZoneBadge,
                    onOptionSelected = { plantZoneBadge = it }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Interests Section
                SectionHeader("Plant Interests")
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    interestOptions.forEach { interest ->
                        FilterChip(
                            selected = selectedInterests.contains(interest),
                            onClick = {
                                selectedInterests = if (selectedInterests.contains(interest)) {
                                    selectedInterests - interest
                                } else {
                                    selectedInterests + interest
                                }
                            },
                            label = { Text(interest) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Experience & Purpose
                SectionHeader("Experience & Purpose")
                
                DropdownSelector(
                    label = "Experience Level",
                    options = experienceOptions,
                    selectedOption = experienceLevel,
                    onOptionSelected = { experienceLevel = it }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Purpose on PlantSpace",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    purposeOptions.forEach { purpose ->
                        FilterChip(
                            selected = selectedPurpose.contains(purpose),
                            onClick = {
                                selectedPurpose = if (selectedPurpose.contains(purpose)) {
                                    selectedPurpose - purpose
                                } else {
                                    selectedPurpose + purpose
                                }
                            },
                            label = { Text(purpose) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Plants Section
                SectionHeader("Your Plants")
                
                Text(
                    text = "Plants You Grow",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlantTextField(
                        value = plantsGrownInput,
                        onValueChange = { plantsGrownInput = it },
                        label = "Add Plant",
                        placeholder = "e.g., Monstera",
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    androidx.compose.material3.FilledIconButton(
                        onClick = {
                            if (plantsGrownInput.isNotBlank()) {
                                plantsGrown = plantsGrown + plantsGrownInput.trim()
                                plantsGrownInput = ""
                            }
                        },
                        enabled = plantsGrownInput.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Plant"
                        )
                    }
                }
                
                if (plantsGrown.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        plantsGrown.forEach { plant ->
                            FilterChip(
                                selected = true,
                                onClick = {
                                    plantsGrown = plantsGrown - plant
                                },
                                label = { Text(plant) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Plants You'd Like to Grow",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlantTextField(
                        value = plantsLikedInput,
                        onValueChange = { plantsLikedInput = it },
                        label = "Add Plant",
                        placeholder = "e.g., Fiddle Leaf Fig",
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    androidx.compose.material3.FilledIconButton(
                        onClick = {
                            if (plantsLikedInput.isNotBlank()) {
                                plantsLiked = plantsLiked + plantsLikedInput.trim()
                                plantsLikedInput = ""
                            }
                        },
                        enabled = plantsLikedInput.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Plant"
                        )
                    }
                }
                
                if (plantsLiked.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        plantsLiked.forEach { plant ->
                            FilterChip(
                                selected = true,
                                onClick = {
                                    plantsLiked = plantsLiked - plant
                                },
                                label = { Text(plant) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Garden Details
                SectionHeader("Garden Details")
                
                DropdownSelector(
                    label = "Garden Type",
                    options = gardenTypeOptions,
                    selectedOption = gardenType,
                    onOptionSelected = { gardenType = it }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                DropdownSelector(
                    label = "Gardening Style",
                    options = styleOptions,
                    selectedOption = gardeningStyle,
                    onOptionSelected = { gardeningStyle = it }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Location & Privacy
                SectionHeader("Location & Privacy")
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlantTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = "City",
                        placeholder = "City",
                        modifier = Modifier.weight(1f)
                    )
                    
                    PlantTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = "State",
                        placeholder = "State",
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                PlantTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = "Country",
                    placeholder = "Country",
                    leadingIcon = Icons.Default.LocationOn,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Show location publicly")
                    Switch(
                        checked = showLocation,
                        onCheckedChange = { showLocation = it }
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Public Profile")
                    Switch(
                        checked = isPublicProfile,
                        onCheckedChange = { isPublicProfile = it }
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Social Links
                SectionHeader("Social Links (Optional)")
                
                SocialLinkInput(
                    platform = "Instagram",
                    value = socialLinks["instagram"] ?: "",
                    onValueChange = { socialLinks = socialLinks + ("instagram" to it) }
                )
                
                SocialLinkInput(
                    platform = "YouTube",
                    value = socialLinks["youtube"] ?: "",
                    onValueChange = { socialLinks = socialLinks + ("youtube" to it) }
                )
                
                PlantTextField(
                    value = website,
                    onValueChange = { website = it },
                    label = "Website (Optional)",
                    placeholder = "https://yourwebsite.com",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.primaryContainer)
    Spacer(modifier = Modifier.height(16.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun SocialLinkInput(
    platform: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(platform) },
        placeholder = { Text("Link or username") },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        singleLine = true
    )
}
