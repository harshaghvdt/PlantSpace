package `in`.theplantsprouts.plantspace.ui.screens.settings.notifications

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
fun SoundVibrationSettingsScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var soundEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }
    var messageSound by remember { mutableStateOf("Default") }
    var notificationSound by remember { mutableStateOf("Default") }
    var inAppSounds by remember { mutableStateOf(true) }
    var inAppVibration by remember { mutableStateOf(true) }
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
                
                val settings = doc.get("soundVibrationSettings") as? Map<*, *>
                soundEnabled = settings?.get("soundEnabled") as? Boolean ?: true
                vibrationEnabled = settings?.get("vibrationEnabled") as? Boolean ?: true
                messageSound = settings?.get("messageSound") as? String ?: "Default"
                notificationSound = settings?.get("notificationSound") as? String ?: "Default"
                inAppSounds = settings?.get("inAppSounds") as? Boolean ?: true
                inAppVibration = settings?.get("inAppVibration") as? Boolean ?: true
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
                        "soundEnabled" to soundEnabled,
                        "vibrationEnabled" to vibrationEnabled,
                        "messageSound" to messageSound,
                        "notificationSound" to notificationSound,
                        "inAppSounds" to inAppSounds,
                        "inAppVibration" to inAppVibration
                    )
                    
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(userId)
                        .update("soundVibrationSettings", settings)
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
                // Notification Sounds
                Text(
                    text = "Notification Sounds",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingToggleItem(
                            icon = Icons.Default.VolumeUp,
                            title = "Notification Sound",
                            description = "Play sound for notifications",
                            checked = soundEnabled,
                            onCheckedChange = { soundEnabled = it }
                        )
                        
                        Divider()
                        
                        SettingToggleItem(
                            icon = Icons.Default.Vibration,
                            title = "Vibration",
                            description = "Vibrate for notifications",
                            checked = vibrationEnabled,
                            onCheckedChange = { vibrationEnabled = it }
                        )
                    }
                }
                
                // Sound Options
                if (soundEnabled) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Message Sound",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            listOf("Default", "Chime", "Bell", "Pop", "Silent").forEach { sound ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = messageSound == sound,
                                        onClick = { messageSound = sound }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(sound)
                                }
                            }
                        }
                    }
                    
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Other Notifications Sound",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            listOf("Default", "Chime", "Bell", "Pop", "Silent").forEach { sound ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = notificationSound == sound,
                                        onClick = { notificationSound = sound }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(sound)
                                }
                            }
                        }
                    }
                }
                
                Divider()
                
                // In-App Settings
                Text(
                    text = "In-App",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingToggleItem(
                            icon = Icons.Default.MusicNote,
                            title = "In-App Sounds",
                            description = "Play sounds for in-app actions",
                            checked = inAppSounds,
                            onCheckedChange = { inAppSounds = it }
                        )
                        
                        Divider()
                        
                        SettingToggleItem(
                            icon = Icons.Default.Vibration,
                            title = "In-App Vibration",
                            description = "Haptic feedback for interactions",
                            checked = inAppVibration,
                            onCheckedChange = { inAppVibration = it }
                        )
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
                        Text(
                            text = "Sound and vibration settings can also be managed from your device's system settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        
        SettingsTopBar(
            title = "Sound & Vibration",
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

@Composable
private fun SettingToggleItem(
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
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
