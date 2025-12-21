package `in`.theplantsprouts.plantspace.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UniversalTopBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    hasUnreadMessages: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Group: Home, Explore
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TopBarIconButton(
                        icon = if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home,
                        isSelected = currentRoute == "home",
                        onClick = { onNavigate("home") },
                        selectedColor = MaterialTheme.colorScheme.primary
                    )
                    
                    TopBarIconButton(
                        icon = if (currentRoute == "explore") Icons.Filled.Explore else Icons.Outlined.Explore,
                        isSelected = currentRoute == "explore",
                        onClick = { onNavigate("explore") }
                    )
                }

                // Center: Active Tab Indicator (Text)
                val activeTitle = when(currentRoute) {
                    "home" -> "Home"
                    "explore" -> "Explore"
                    "messages" -> "Chat"
                    "profile/me" -> "Profile"
                    "settings" -> "Settings"
                    else -> null
                }

                val tabOrder = listOf("home", "explore", "messages", "profile/me")
                
                if (activeTitle != null) {
                    androidx.compose.animation.AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = {
                            val initialIndex = tabOrder.indexOf(initialState)
                            val targetIndex = tabOrder.indexOf(targetState)
                            
                            if (initialIndex != -1 && targetIndex != -1) {
                                if (targetIndex > initialIndex) {
                                    // Slide left (moving to right tab)
                                    (androidx.compose.animation.slideInHorizontally { width -> width } + androidx.compose.animation.fadeIn())
                                        .togetherWith(androidx.compose.animation.slideOutHorizontally { width -> -width } + androidx.compose.animation.fadeOut())
                                } else {
                                    // Slide right (moving to left tab)
                                    (androidx.compose.animation.slideInHorizontally { width -> -width } + androidx.compose.animation.fadeIn())
                                        .togetherWith(androidx.compose.animation.slideOutHorizontally { width -> width } + androidx.compose.animation.fadeOut())
                                }
                            } else {
                                // Default fade if not in tab order (e.g. settings)
                                androidx.compose.animation.fadeIn().togetherWith(androidx.compose.animation.fadeOut())
                            }
                        },
                        label = "TitleAnimation"
                    ) { _ ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        ) {
                            Text(
                                text = activeTitle,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp)) 
                }

                // Right Group: Chat, Profile
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box {
                        TopBarIconButton(
                            icon = if (currentRoute == "messages") Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                            isSelected = currentRoute == "messages",
                            onClick = { onNavigate("messages") }
                        )
                        // Notification Dot
                        if (hasUnreadMessages) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.error, CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            )
                        }
                    }

                    TopBarIconButton(
                        icon = if (currentRoute == "profile/me") Icons.Filled.Person else Icons.Outlined.Person,
                        isSelected = currentRoute == "profile/me",
                        onClick = { onNavigate("profile/me") }
                    )
                }
            }
        }
    }
}

@Composable
fun TopBarIconButton(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val scale by animateFloatAsState(targetValue = if (isSelected) 1.1f else 1f, label = "scale")
    val tint by animateColorAsState(
        targetValue = if (isSelected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tint"
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f) else Color.Transparent,
        label = "bg"
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
    }
}
