package `in`.theplantsprouts.plantspace.ui.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.model.EngagementMetrics
import `in`.theplantsprouts.plantspace.data.model.UserAnalytics
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.ui.components.MainScaffold
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.AnalyticsViewModel

/**
 * Analytics Dashboard Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsDashboardScreen(
    navController: NavController,
    analyticsViewModel: AnalyticsViewModel = viewModel()
) {
    val userAnalyticsResult by analyticsViewModel.userAnalytics.collectAsState()
    val engagementMetricsResult by analyticsViewModel.engagementMetrics.collectAsState()
    val selectedPeriod by analyticsViewModel.selectedPeriod.collectAsState()
    
    MainScaffold(
        navController = navController,
        currentTab = "Analytics",
        currentRoute = Screen.Home.route,
        unreadMessageCount = 0,
        notificationCount = 0
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Time Period Selector
            item {
                TimePeriodSelector(
                    selectedPeriod = selectedPeriod,
                    onPeriodSelected = { analyticsViewModel.setTimePeriod(it) }
                )
            }
            
            // Overview Cards
            item {
                when (userAnalyticsResult) {
                    is Result.Success -> {
                        val analytics = (userAnalyticsResult as Result.Success<UserAnalytics>).data
                        OverviewCards(analytics)
                    }
                    is Result.Loading -> {
                        LoadingCard()
                    }
                    is Result.Error -> {
                        ErrorCard()
                    }
                }
            }
            
            // Engagement Chart
            item {
                Text(
                    text = "Engagement Trends",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            item {
                when (engagementMetricsResult) {
                    is Result.Success -> {
                        val metrics = (engagementMetricsResult as Result.Success<List<EngagementMetrics>>).data
                        EngagementChart(metrics)
                    }
                    is Result.Loading -> {
                        LoadingCard()
                    }
                    is Result.Error -> {
                        ErrorCard()
                    }
                }
            }
            
            // Detailed Metrics
            item {
                Text(
                    text = "Detailed Metrics",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            item {
                when (engagementMetricsResult) {
                    is Result.Success -> {
                        val metrics = (engagementMetricsResult as Result.Success<List<EngagementMetrics>>).data
                        DetailedMetricsCards(metrics)
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun TimePeriodSelector(
    selectedPeriod: Int,
    onPeriodSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PeriodChip("7D", 7, selectedPeriod == 7) { onPeriodSelected(7) }
        PeriodChip("30D", 30, selectedPeriod == 30) { onPeriodSelected(30) }
        PeriodChip("90D", 90, selectedPeriod == 90) { onPeriodSelected(90) }
    }
}

@Composable
private fun RowScope.PeriodChip(
    label: String,
    days: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.weight(1f)
    )
}

@Composable
private fun OverviewCards(analytics: UserAnalytics) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Posts",
                value = analytics.totalPosts.toString(),
                icon = Icons.Default.Article,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Followers",
                value = analytics.totalFollowers.toString(),
                icon = Icons.Default.Group,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Likes",
                value = analytics.totalLikes.toString(),
                icon = Icons.Default.Favorite,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Comments",
                value = analytics.totalComments.toString(),
                icon = Icons.Default.Comment,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        }
        
        // Engagement Rate Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Engagement Rate",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = String.format("%.1f%%", analytics.engagementRate),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EngagementChart(metrics: List<EngagementMetrics>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Daily Engagement",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // Simple bar chart visualization
            if (metrics.isEmpty()) {
                Text(
                    text = "No data available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                val maxEngagement = metrics.maxOfOrNull { it.totalEngagement } ?: 1
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    metrics.forEach { metric ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = metric.date.substring(5), // Show MM-DD
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.width(50.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            val barWidth = if (maxEngagement > 0) {
                                (metric.totalEngagement.toFloat() / maxEngagement.toFloat())
                            } else 0f
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(barWidth)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                            
                            Text(
                                text = metric.totalEngagement.toString(),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.width(40.dp),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailedMetricsCards(metrics: List<EngagementMetrics>) {
    val totalLikes = metrics.sumOf { it.likes }
    val totalComments = metrics.sumOf { it.comments }
    val totalShares = metrics.sumOf { it.shares }
    val totalProfileViews = metrics.sumOf { it.profileViews }
    val totalFollowers = metrics.sumOf { it.newFollowers }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetricDetailCard(
            title = "Total Likes",
            value = totalLikes,
            icon = Icons.Default.Favorite,
            color = Color(0xFFE91E63)
        )
        MetricDetailCard(
            title = "Total Comments",
            value = totalComments,
            icon = Icons.Default.Comment,
            color = Color(0xFF2196F3)
        )
        MetricDetailCard(
            title = "Total Shares",
            value = totalShares,
            icon = Icons.Default.Share,
            color = Color(0xFF4CAF50)
        )
        MetricDetailCard(
            title = "Profile Views",
            value = totalProfileViews,
            icon = Icons.Default.Visibility,
            color = Color(0xFF9C27B0)
        )
        MetricDetailCard(
            title = "New Followers",
            value = totalFollowers,
            icon = Icons.Default.PersonAdd,
            color = Color(0xFFFF9800)
        )
    }
}

@Composable
private fun MetricDetailCard(
    title: String,
    value: Int,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = color
            )
        }
    }
}

@Composable
private fun LoadingCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun ErrorCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = "Error",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Failed to load analytics",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}
