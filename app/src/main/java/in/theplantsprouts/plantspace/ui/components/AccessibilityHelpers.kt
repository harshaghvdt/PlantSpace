package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.AnnotatedString

/**
 * Accessibility Helpers for PlantSpace
 * Enhanced semantic properties for better screen reader support
 */

/**
 * Semantic button modifier - Makes any composable accessible as a button
 */
@Composable
fun Modifier.semanticButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true
): Modifier = this
    .semantics(mergeDescendants = true) {
        contentDescription = label
        role = Role.Button
        if (!enabled) {
            disabled()
        }
    }
    .clickable(
        enabled = enabled,
        onClick = onClick,
        indication = null,
        interactionSource = remember { MutableInteractionSource() }
    )

/**
 * Semantic checkbox modifier
 */
fun Modifier.semanticCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
): Modifier = this.semantics(mergeDescendants = true) {
    contentDescription = label
    role = Role.Checkbox
    stateDescription = if (checked) "Checked" else "Unchecked"
    if (!enabled) {
        disabled()
    }
    onClick {
        onCheckedChange(!checked)
        true
    }
}

/**
 * Semantic switch modifier
 */
fun Modifier.semanticSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
): Modifier = this.semantics(mergeDescendants = true) {
    contentDescription = label
    role = Role.Switch
    stateDescription = if (checked) "On" else "Off"
    if (!enabled) {
        disabled()
    }
    onClick {
        onCheckedChange(!checked)
        true
    }
}

/**
 * Semantic radio button modifier
 */
fun Modifier.semanticRadioButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
): Modifier = this.semantics(mergeDescendants = true) {
    contentDescription = label
    role = Role.RadioButton
    stateDescription = if (selected) "Selected" else "Not selected"
    if (!enabled) {
        disabled()
    }
    onClick {
        onClick()
        true
    }
}

/**
 * Semantic tab modifier
 */
fun Modifier.semanticTab(
    label: String,
    selected: Boolean,
    index: Int,
    onClick: () -> Unit
): Modifier = this.semantics(mergeDescendants = true) {
    contentDescription = label
    role = Role.Tab
    stateDescription = if (selected) "Selected" else "Not selected"
    onClick {
        onClick()
        true
    }
}

/**
 * Semantic image modifier
 */
fun Modifier.semanticImage(
    contentDescription: String
): Modifier = this.semantics {
    this.contentDescription = contentDescription
    role = Role.Image
}

/**
 * Semantic heading modifier - For screen reader navigation
 */
fun Modifier.semanticHeading(
    level: Int = 1
): Modifier = this.semantics {
    heading()
}

/**
 * Semantic list modifier
 */
fun Modifier.semanticList(): Modifier = this.semantics {
    // Mark as collection
}

/**
 * Semantic list item modifier
 */
fun Modifier.semanticListItem(
    index: Int,
    total: Int
): Modifier = this.semantics {
    // Announce position in list
    stateDescription = "Item $index of $total"
}

/**
 * Live region modifier - For dynamic content announcements
 */
fun Modifier.liveRegion(
    priority: LiveRegionMode = LiveRegionMode.Polite
): Modifier = this.semantics {
    liveRegion = priority
}

/**
 * Disabled modifier - Marks element as disabled
 */
fun Modifier.semanticDisabled(): Modifier = this.semantics {
    disabled()
}

/**
 * Hidden from accessibility modifier
 */
fun Modifier.accessibilityHidden(): Modifier = this.clearAndSetSemantics { }

/**
 * Merge descendants modifier - Combines child semantics
 */
fun Modifier.mergeSemantics(): Modifier = this.semantics(mergeDescendants = true) { }

/**
 * Custom action modifier - Add custom accessibility actions
 */
fun Modifier.customAccessibilityAction(
    label: String,
    action: () -> Boolean
): Modifier = this.semantics {
    customActions = listOf(
        CustomAccessibilityAction(label = label, action = action)
    )
}

/**
 * Expandable/Collapsible semantic modifier
 */
fun Modifier.semanticExpandable(
    label: String,
    expanded: Boolean,
    onToggle: () -> Unit
): Modifier = this.semantics(mergeDescendants = true) {
    contentDescription = label
    stateDescription = if (expanded) "Expanded" else "Collapsed"
    onClick {
        onToggle()
        true
    }
}

/**
 * Progress semantic modifier
 */
fun Modifier.semanticProgress(
    progress: Float,
    label: String? = null
): Modifier = this.semantics {
    progressBarRangeInfo = ProgressBarRangeInfo(
        current = progress,
        range = 0f..1f
    )
    if (label != null) {
        contentDescription = label
    }
}

/**
 * Text input semantic modifier
 */
fun Modifier.semanticTextInput(
    value: String,
    label: String,
    isPassword: Boolean = false
): Modifier = this.semantics {
    contentDescription = label
    role = Role.Button
    text = AnnotatedString(value)
    if (isPassword) {
        password()
    }
}

/**
 * Announce for accessibility - Programmatic announcement
 */
@Composable
fun announceForAccessibility(message: String) {
    // This would trigger TalkBack/VoiceOver announcement
    // Implementation depends on platform APIs
}
