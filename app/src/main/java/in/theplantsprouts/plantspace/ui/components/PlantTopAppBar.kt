package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.theplantsprouts.plantspace.ui.utils.rememberHapticFeedback
import `in`.theplantsprouts.plantspace.ui.utils.rememberSoundFeedback

/**
 * Modern Floating Top App Bar with theme-aware capsule
 * Features: Floating design, circular edges, automatic theme adaptation, smooth animations
 * 
 * Layout:
 * [🏠] [🔍]    [Home (Capsule)]    [💬] [👤]
 * 
 * Design: Floating bar with 16dp margins, 32dp circular edges,
 * capsule uses MaterialTheme.colorScheme.tertiaryContainer (adapts to Plant/Material themes)
 */
@Composable
fun PlantTopAppBar(
    currentTab: String,
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    unreadMessageCount: Int = 0
) {
    val haptic = rememberHapticFeedback()
    val sound = rememberSoundFeedback()
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
    
    // Floating navigation bar with status bar padding and horizontal margins
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(statusBarPadding)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Rounded floating container with circular edges
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            shape = RoundedCornerShape(32.dp),  // Fully circular edges
            shadowElevation = 6.dp,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: Home and Explore icons
                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconOnlyButton(
                        onClick = {
                            haptic.softHaptic()
                            sound.playTapSound()
                            onHomeClick()
                        },
                        activeIcon = Icons.Filled.Home,
                        inactiveIcon = Icons.Outlined.Home,
                        contentDescription = "Home",
                        isActive = currentTab == "Home"
                    )
                    
                    IconOnlyButton(
                        onClick = {
                            haptic.softHaptic()
                            sound.playTapSound()
                            onExploreClick()
                        },
                        activeIcon = Icons.Filled.Search,
                        inactiveIcon = Icons.Outlined.Search,
                        contentDescription = "Explore",
                        isActive = currentTab == "Explore"
                    )
                }
            
                // Center: Solid primary capsule with current tab name
                SolidCapsule(currentTab = currentTab)
            
                // Right Side: Messages and Profile icons
                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box {
                        IconOnlyButton(
                            onClick = {
                                haptic.softHaptic()
                                sound.playTapSound()
                                onMessagesClick()
                            },
                            activeIcon = Icons.Filled.ChatBubbleOutline,
                            inactiveIcon = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Messages",
                            isActive = currentTab == "Messages"
                        )
                        
                        // Unread message badge
                        if (unreadMessageCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 2.dp, end = 2.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unreadMessageCount > 9) "9+" else unreadMessageCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onError,
                                    fontSize = MaterialTheme.typography.labelSmall.fontSize * 0.6f
                                )
                            }
                        }
                    }
                    
                    IconOnlyButton(
                        onClick = {
                            haptic.softHaptic()
                            sound.playTapSound()
                            onProfileClick()
                        },
                        activeIcon = Icons.Filled.Person,
                        inactiveIcon = Icons.Outlined.Person,
                        contentDescription = "Profile",
                        isActive = currentTab == "Profile"
                    )
                }
            }
        }
    }
}

/**
 * Icon-only button with scale effect (no background container)
 */
@Composable
private fun IconOnlyButton(
    onClick: () -> Unit,
    activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "icon_scale"
    )
    
    val iconColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isActive) 
            MaterialTheme.colorScheme.primary 
        else 
            MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 200),
        label = "icon_color"
    )
    
    IconButton(
        onClick = onClick,
        modifier = modifier
            .scale(scale)
            .size(48.dp),
        interactionSource = interactionSource
    ) {
        Icon(
            imageVector = if (isActive) activeIcon else inactiveIcon,
            contentDescription = contentDescription,
            modifier = Modifier.size(26.dp),
            tint = iconColor
        )
    }
}

/**
 * Solid capsule component with smooth transitions
 */
@Composable
private fun SolidCapsule(
    currentTab: String,
    modifier: Modifier = Modifier
) {
    // Theme-aware capsule color from MaterialTheme
    val capsuleColor = MaterialTheme.colorScheme.tertiaryContainer
    val onCapsuleColor = MaterialTheme.colorScheme.onTertiaryContainer
    
    AnimatedContent(
        targetState = currentTab,
        transitionSpec = {
            (slideInHorizontally(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) { width -> width / 2 } + fadeIn(animationSpec = tween(200))).togetherWith(
                slideOutHorizontally(
                    animationSpec = tween(150)
                ) { width -> -width / 2 } + fadeOut(animationSpec = tween(150))
            )
        },
        label = "tab_name_animation"
    ) { tabName ->
        Surface(
            modifier = modifier
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = capsuleColor.copy(alpha = 0.3f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = capsuleColor,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tabName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = onCapsuleColor
                )
            }
        }
    }
}
