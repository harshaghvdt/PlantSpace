package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Material 3 Badges for PlantSpace
 * Theme-aware components that work with both Plant and Material 3 themes
 */

/**
 * Plant Badge - Simple notification badge
 */
@Composable
fun PlantBadge(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.error,
    contentColor: Color = MaterialTheme.colorScheme.onError
) {
    Badge(
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor
    )
}

/**
 * Plant Badge with Content - Shows count or text
 */
@Composable
fun PlantBadgeWithContent(
    content: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.error,
    contentColor: Color = MaterialTheme.colorScheme.onError
) {
    Badge(
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = content,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

/**
 * Badged Box - Wraps any composable with a badge
 */
@Composable
fun PlantBadgedBox(
    modifier: Modifier = Modifier,
    badge: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    BadgedBox(
        badge = badge,
        modifier = modifier,
        content = content
    )
}

/**
 * Count Badge - Shows numeric count
 */
@Composable
fun CountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    maxCount: Int = 99,
    containerColor: Color = MaterialTheme.colorScheme.error,
    contentColor: Color = MaterialTheme.colorScheme.onError
) {
    if (count > 0) {
        Badge(
            modifier = modifier,
            containerColor = containerColor,
            contentColor = contentColor
        ) {
            Text(
                text = if (count > maxCount) "$maxCount+" else count.toString(),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

/**
 * Status Badge - For online/offline status
 */
@Composable
fun StatusBadge(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Badge(
        modifier = modifier.size(12.dp),
        containerColor = if (isOnline) {
            Color(0xFF4CAF50) // Green
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        contentColor = Color.Transparent
    )
}

/**
 * Notification Badge - Dot indicator
 */
@Composable
fun NotificationBadge(
    hasNotification: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.error
) {
    if (hasNotification) {
        Badge(
            modifier = modifier.size(8.dp),
            containerColor = color,
            contentColor = Color.Transparent
        )
    }
}

/**
 * Custom Badge - Fully customizable
 */
@Composable
fun CustomBadge(
    text: String?,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    textColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    if (text != null) {
        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.extraSmall,
            color = backgroundColor
        ) {
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
