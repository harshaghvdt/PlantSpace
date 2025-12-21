package `in`.theplantsprouts.plantspace.ui.screens.home

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import `in`.theplantsprouts.plantspace.data.model.Post
import `in`.theplantsprouts.plantspace.data.util.Result
import `in`.theplantsprouts.plantspace.ui.components.UniversalBottomCapsule
import `in`.theplantsprouts.plantspace.ui.components.UniversalTopBar
import `in`.theplantsprouts.plantspace.ui.navigation.Screen
import `in`.theplantsprouts.plantspace.ui.viewmodel.PostViewModel

/**
 * Home Screen - Main feed showing posts (sprouts) from users
 * Features: Scrollable feed, pull-to-refresh, post interactions
 */
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: PostViewModel = viewModel(),
    showNavigation: Boolean = true
) {
    val feedState by viewModel.feedPosts.collectAsState()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    
    // Extract posts from state - no mock data
    val posts = when (feedState) {
        is Result.Success -> (feedState as Result.Success<List<Post>>).data
        is Result.Error -> emptyList() // Show empty state on error
        Result.Loading -> emptyList()
    }
    
    val isLoading = feedState is Result.Loading
    val hasError = feedState is Result.Error
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when {
            isLoading -> {
                // Loading state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            hasError -> {
                // Error state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚠️\n\nFailed to load posts.\nPlease check your connection and try again.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            posts.isEmpty() -> {
                // Empty state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🌱\n\nYour greenhouse is empty!\nFollow some gardeners to see their sprouts.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                // Post feed
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 140.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    items(
                        items = posts,
                        key = { post -> post.id }
                    ) { post ->
                        // Determine Post Style
                        val isHelpRequest = post.content.contains("help", ignoreCase = true) || 
                                          post.hashtags.any { it.contains("help", ignoreCase = true) }
                        val isInspiration = post.imageUrls.size > 1
                        
                        when {
                            isHelpRequest -> {
                                HelpRequestPostItem(
                                    post = post,
                                    onPostClick = { navController.navigate(Screen.PostDetail.createRoute(post.id)) },
                                    onUserClick = { navController.navigate(Screen.Profile.createRoute(post.author.id)) },
                                    onLikeClick = { viewModel.toggleLike(post.id) },
                                    onCommentClick = { navController.navigate(Screen.PostDetail.createRoute(post.id)) },
                                    onShareClick = { sharePost(context, post) },
                                    onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                                    onMoreClick = { Toast.makeText(context, "More options coming soon", Toast.LENGTH_SHORT).show() }
                                )
                            }
                            isInspiration -> {
                                InspirationPostItem(
                                    post = post,
                                    onPostClick = { navController.navigate(Screen.PostDetail.createRoute(post.id)) },
                                    onUserClick = { navController.navigate(Screen.Profile.createRoute(post.author.id)) },
                                    onLikeClick = { viewModel.toggleLike(post.id) },
                                    onCommentClick = { navController.navigate(Screen.PostDetail.createRoute(post.id)) },
                                    onShareClick = { sharePost(context, post) },
                                    onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                                    onMoreClick = { Toast.makeText(context, "More options coming soon", Toast.LENGTH_SHORT).show() }
                                )
                            }
                            else -> {
                                StandardPostItem(
                                    post = post,
                                    onPostClick = { navController.navigate(Screen.PostDetail.createRoute(post.id)) },
                                    onUserClick = { navController.navigate(Screen.Profile.createRoute(post.author.id)) },
                                    onLikeClick = { viewModel.toggleLike(post.id) },
                                    onCommentClick = { navController.navigate(Screen.PostDetail.createRoute(post.id)) },
                                    onShareClick = { sharePost(context, post) },
                                    onBookmarkClick = { viewModel.toggleBookmark(post.id) },
                                    onMoreClick = { Toast.makeText(context, "More options coming soon", Toast.LENGTH_SHORT).show() }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Universal Top Bar
        if (showNavigation) {
            UniversalTopBar(
                currentRoute = Screen.Home.route,
                onNavigate = { route ->
                    if (route != Screen.Home.route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        // Universal Bottom Capsule
        if (showNavigation) {
            UniversalBottomCapsule(
                onAddClick = {
                    navController.navigate(Screen.CreatePost.route)
                },
                onNotificationsClick = {
                    navController.navigate(Screen.Notifications.route)
                },
                onBookmarksClick = {
                    navController.navigate(Screen.Bookmarks.route)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

private fun sharePost(context: android.content.Context, post: Post) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "${post.content}\n\nShared via PlantSpace")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, null)
    context.startActivity(shareIntent)
}
