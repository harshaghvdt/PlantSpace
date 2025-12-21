package `in`.theplantsprouts.plantspace.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.theplantsprouts.plantspace.data.model.*
import `in`.theplantsprouts.plantspace.data.repository.AnalyticsRepository
import `in`.theplantsprouts.plantspace.data.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Analytics operations
 */
class AnalyticsViewModel : ViewModel() {
    
    private val repository = AnalyticsRepository()
    
    // State for user analytics
    private val _userAnalytics = MutableStateFlow<Result<UserAnalytics>>(Result.Loading)
    val userAnalytics: StateFlow<Result<UserAnalytics>> = _userAnalytics.asStateFlow()
    
    // State for engagement metrics
    private val _engagementMetrics = MutableStateFlow<Result<List<EngagementMetrics>>>(Result.Loading)
    val engagementMetrics: StateFlow<Result<List<EngagementMetrics>>> = _engagementMetrics.asStateFlow()
    
    // State for content analytics
    private val _contentAnalytics = MutableStateFlow<Result<ContentAnalytics>?>(null)
    val contentAnalytics: StateFlow<Result<ContentAnalytics>?> = _contentAnalytics.asStateFlow()
    
    // State for app analytics
    private val _appAnalytics = MutableStateFlow<Result<AppAnalytics>>(Result.Loading)
    val appAnalytics: StateFlow<Result<AppAnalytics>> = _appAnalytics.asStateFlow()
    
    // Selected time period for metrics
    private val _selectedPeriod = MutableStateFlow(7) // days
    val selectedPeriod: StateFlow<Int> = _selectedPeriod.asStateFlow()
    
    init {
        loadUserAnalytics()
        loadEngagementMetrics()
    }
    
    /**
     * Load user analytics
     */
    fun loadUserAnalytics(userId: String? = null) {
        viewModelScope.launch {
            _userAnalytics.value = Result.Loading
            val result = repository.getUserAnalytics(userId)
            _userAnalytics.value = result
        }
    }
    
    /**
     * Load engagement metrics
     */
    fun loadEngagementMetrics(days: Int = 7, userId: String? = null) {
        viewModelScope.launch {
            _engagementMetrics.value = Result.Loading
            val result = repository.getEngagementMetrics(days, userId)
            _engagementMetrics.value = result
        }
    }
    
    /**
     * Load content analytics for a post
     */
    fun loadContentAnalytics(postId: String) {
        viewModelScope.launch {
            _contentAnalytics.value = Result.Loading
            val result = repository.getContentAnalytics(postId)
            _contentAnalytics.value = result
        }
    }
    
    /**
     * Load app-wide analytics
     */
    fun loadAppAnalytics() {
        viewModelScope.launch {
            _appAnalytics.value = Result.Loading
            val result = repository.getAppAnalytics()
            _appAnalytics.value = result
        }
    }
    
    /**
     * Set time period for metrics
     */
    fun setTimePeriod(days: Int) {
        _selectedPeriod.value = days
        loadEngagementMetrics(days)
    }
    
    /**
     * Track an event
     */
    fun trackEvent(eventType: AnalyticsEventType, properties: Map<String, Any> = emptyMap()) {
        viewModelScope.launch {
            repository.trackEvent(eventType, properties)
        }
    }
    
    /**
     * Track screen view
     */
    fun trackScreenView(screenName: String, screenClass: String) {
        repository.trackScreenView(screenName, screenClass)
    }
    
    /**
     * Set user properties
     */
    fun setUserProperties(properties: Map<String, String>) {
        repository.setUserProperties(properties)
    }
    
    /**
     * Refresh all analytics
     */
    fun refresh() {
        loadUserAnalytics()
        loadEngagementMetrics(_selectedPeriod.value)
    }
    
    /**
     * Get summary stats
     */
    fun getSummaryStats(): Map<String, Any> {
        val analytics = when (val result = _userAnalytics.value) {
            is Result.Success -> result.data
            else -> return emptyMap()
        }
        
        return mapOf(
            "totalPosts" to analytics.totalPosts,
            "totalFollowers" to analytics.totalFollowers,
            "totalLikes" to analytics.totalLikes,
            "engagementRate" to String.format("%.1f%%", analytics.engagementRate)
        )
    }
    
    /**
     * Get growth trend
     */
    fun getGrowthTrend(): String {
        val metrics = when (val result = _engagementMetrics.value) {
            is Result.Success -> result.data
            else -> return "N/A"
        }
        
        if (metrics.size < 2) return "N/A"
        
        val recent = metrics.takeLast(3).sumOf { it.totalEngagement }
        val previous = metrics.dropLast(3).takeLast(3).sumOf { it.totalEngagement }
        
        return when {
            recent > previous -> "↑ Growing"
            recent < previous -> "↓ Declining"
            else -> "→ Stable"
        }
    }
}
