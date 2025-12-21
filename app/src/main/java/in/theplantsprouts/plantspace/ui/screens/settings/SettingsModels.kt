package `in`.theplantsprouts.plantspace.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data class representing a settings item
 */
data class SettingsItem(
    val icon: ImageVector,
    val title: String,
    val subtitle: String? = null,
    val trailing: (@Composable () -> Unit)? = null,
    val badge: String? = null,  // For "NEW!" or count badges
    val enabled: Boolean = true, // For disabled states
    val dangerous: Boolean = false, // For destructive actions (red color)
    val onClick: () -> Unit
)
