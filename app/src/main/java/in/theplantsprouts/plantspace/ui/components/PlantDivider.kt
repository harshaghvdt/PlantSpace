package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Material 3 Dividers for PlantSpace
 * Theme-aware components that work with both Plant and Material 3 themes
 */

/**
 * Plant Horizontal Divider
 */
@Composable
fun PlantHorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color
    )
}

/**
 * Plant Vertical Divider
 */
@Composable
fun PlantVerticalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    VerticalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color
    )
}

/**
 * Divider with Padding
 */
@Composable
fun PaddedDivider(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    HorizontalDivider(
        modifier = modifier.padding(
            horizontal = horizontalPadding,
            vertical = verticalPadding
        ),
        color = color
    )
}

/**
 * Divider with Text - "OR" divider
 */
@Composable
fun TextDivider(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = color
        )
        
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = color
        )
    }
}

/**
 * Section Divider - Thicker divider for sections
 */
@Composable
fun SectionDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 4.dp,
    color: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color
    )
}

/**
 * Inset Divider - Divider with left inset for lists
 */
@Composable
fun InsetDivider(
    modifier: Modifier = Modifier,
    insetStart: Dp = 72.dp,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    HorizontalDivider(
        modifier = modifier.padding(start = insetStart),
        color = color
    )
}
