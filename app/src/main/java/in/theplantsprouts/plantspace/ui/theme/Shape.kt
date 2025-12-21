package `in`.theplantsprouts.plantspace.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Material 3 Shape System for PlantSpace
 * 
 * Defines shape tokens for both Plant Theme and Material 3 Theme
 * Plant Theme uses more organic, rounded shapes
 * Material 3 Theme uses standard M3 specifications
 */

// Plant Theme Shapes - More organic and rounded for nature feel
val PlantShapes = Shapes(
    // Extra Small - Small chips, badges
    extraSmall = RoundedCornerShape(8.dp),
    
    // Small - Outlined buttons, small cards
    small = RoundedCornerShape(12.dp),
    
    // Medium - Filled buttons, standard cards, text fields
    medium = RoundedCornerShape(16.dp),
    
    // Large - FABs, large cards, bottom sheets
    large = RoundedCornerShape(20.dp),
    
    // Extra Large - Large dialogs, prominent cards
    extraLarge = RoundedCornerShape(28.dp)
)



/**
 * Additional shape utilities for specific use cases
 */

// Fully rounded shapes for pills and capsules
object FullyRoundedShapes {
    val small = RoundedCornerShape(100.dp)  // Pills, tags
    val medium = RoundedCornerShape(100.dp) // Capsule buttons
    val large = RoundedCornerShape(100.dp)  // Large pills
}

// Top-only rounded shapes for bottom sheets
object TopRoundedShapes {
    val small = RoundedCornerShape(
        topStart = 12.dp,
        topEnd = 12.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
    
    val medium = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
    
    val large = RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
}

// Bottom-only rounded shapes for top app bars (if needed)
object BottomRoundedShapes {
    val small = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 12.dp,
        bottomEnd = 12.dp
    )
    
    val medium = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 16.dp,
        bottomEnd = 16.dp
    )
}

// Asymmetric shapes for unique components
object AsymmetricShapes {
    // More rounded on one side
    val startRounded = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 8.dp,
        bottomStart = 20.dp,
        bottomEnd = 8.dp
    )
    
    val endRounded = RoundedCornerShape(
        topStart = 8.dp,
        topEnd = 20.dp,
        bottomStart = 8.dp,
        bottomEnd = 20.dp
    )
}
