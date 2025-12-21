package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import `in`.theplantsprouts.plantspace.ui.utils.rememberHapticFeedback
import `in`.theplantsprouts.plantspace.ui.utils.rememberSoundFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Floating Bottom-Right Capsule with expandable menu
 * Features: Create Post + expandable menu (Notifications, Bookmarks, Settings)
 * Premium animations with particle glow effects
 */
@Composable
fun FloatingBottomCapsule(
    onCreatePostClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentRoute: String = "",
    notificationCount: Int = 0,
    isVisible: Boolean = true
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    val haptic = rememberHapticFeedback()
    val sound = rememberSoundFeedback()
    
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ),
        exit = fadeOut() + scaleOut()
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(bottom = 24.dp, end = 20.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            // Expandable menu items
            AnimatedVisibility(
                visible = isMenuExpanded,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    expandFrom = Alignment.Bottom
                ) + fadeIn(animationSpec = tween(200)),
                exit = shrinkVertically(
                    animationSpec = tween(200),
                    shrinkTowards = Alignment.Bottom
                ) + fadeOut(animationSpec = tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .padding(bottom = 80.dp)
                        .offset(x = (-4).dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    // Settings
                    MenuItemButton(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        isActive = currentRoute.contains("settings"),
                        delay = 0,
                        onClick = {
                            haptic.softHaptic()
                            sound.playTapSound()
                            isMenuExpanded = false
                            onSettingsClick()
                        }
                    )
                    
                    // Bookmarks
                    MenuItemButton(
                        icon = Icons.Default.Bookmark,
                        label = "Bookmarks",
                        isActive = currentRoute.contains("bookmarks"),
                        delay = 50,
                        onClick = {
                            haptic.softHaptic()
                            sound.playTapSound()
                            isMenuExpanded = false
                            onBookmarksClick()
                        }
                    )
                    
                    // Notifications with badge
                    Box {
                        MenuItemButton(
                            icon = Icons.Default.Notifications,
                            label = "Notifications",
                            isActive = currentRoute.contains("notifications"),
                            delay = 100,
                            onClick = {
                                haptic.softHaptic()
                                sound.playTapSound()
                                isMenuExpanded = false
                                onNotificationsClick()
                            }
                        )
                        
                        if (notificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-4).dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (notificationCount > 9) "9+" else notificationCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onError,
                                    fontSize = MaterialTheme.typography.labelSmall.fontSize * 0.75f
                                )
                            }
                        }
                    }
                }
            }
            
            // Main capsule with Create Post and Menu buttons
            Surface(
                modifier = Modifier
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(32.dp),
                        clip = false
                    ),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Menu toggle button
                    MenuToggleButton(
                        isExpanded = isMenuExpanded,
                        onClick = {
                            haptic.lightHaptic()
                            sound.playChimeSound(0.3f)
                            isMenuExpanded = !isMenuExpanded
                        }
                    )
                    
                    // Create Post button with particle glow
                    CreatePostButton(
                        onClick = {
                            haptic.mediumHaptic()
                            sound.playChimeSound()
                            onCreatePostClick()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Menu item button with staggered fade-in animation
 */
@Composable
private fun MenuItemButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    delay: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(delay)
        isVisible = true
    }
    
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else if (isVisible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "menu_item_scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "menu_item_alpha"
    )
    
    Row(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .background(
                color = if (isActive)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = if (isActive)
                MaterialTheme.colorScheme.onPrimaryContainer
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isActive)
                MaterialTheme.colorScheme.onPrimaryContainer
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Menu toggle button with rotation animation
 */
@Composable
private fun MenuToggleButton(
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "menu_rotation"
    )
    
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "menu_toggle_scale"
    )
    
    SmallFloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .scale(scale)
            .rotate(rotation),
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        interactionSource = interactionSource
    ) {
        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = if (isExpanded) "Close Menu" else "Open Menu",
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Create Post button with spring pop and particle glow effect
 */
@Composable
private fun CreatePostButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "create_post_scale"
    )
    
    val glowAlpha = remember { Animatable(0.3f) }
    val scope = rememberCoroutineScope()
    
    val primaryColor = MaterialTheme.colorScheme.primary
    
    FloatingActionButton(
        onClick = {
            onClick()
            // Trigger particle glow burst
            scope.launch {
                glowAlpha.animateTo(
                    targetValue = 0.8f,
                    animationSpec = tween(durationMillis = 150)
                )
                glowAlpha.animateTo(
                    targetValue = 0.3f,
                    animationSpec = tween(durationMillis = 400)
                )
            }
        },
        modifier = modifier
            .size(56.dp)
            .scale(scale)
            .drawBehind {
                // Particle glow effect
                val glowRadius = size.maxDimension * 0.9f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = glowAlpha.value),
                            primaryColor.copy(alpha = glowAlpha.value * 0.5f),
                            Color.Transparent
                        ),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        interactionSource = interactionSource
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Create Post",
            modifier = Modifier.size(28.dp)
        )
    }
}
