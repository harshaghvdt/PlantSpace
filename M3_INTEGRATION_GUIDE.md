# Material 3 Components - Integration Guide

**Date:** December 5, 2025  
**Status:** 🔧 Integration in Progress

---

## Quick Integration Checklist

### ✅ Step 1: Update Build Configuration
Already done! The following have been added:
- Material 3 Adaptive dependencies
- Updated libs.versions.toml
- Updated app/build.gradle.kts

**Action Required:** Sync Gradle
```bash
./gradlew --refresh-dependencies
```

---

## 📱 Using Adaptive Layouts

### Replace MainScaffold with AdaptiveMainScaffold

**Before:**
```kotlin
MainScaffold(
    navController = navController,
    currentTab = currentTab,
    currentRoute = currentRoute,
    notificationCount = notificationCount
) { paddingValues ->
    // Content
}
```

**After:**
```kotlin
AdaptiveMainScaffold(
    navController = navController,
    currentTab = currentTab,
    currentRoute = currentRoute,
    notificationCount = notificationCount
) { paddingValues ->
    // Content - works on phone, tablet, and desktop!
}
```

**What Changes:**
- Phone: Same PlantTopAppBar + FloatingBottomCapsule
- Tablet: NavigationRail + TopBar + Extended FAB
- Desktop: Dual rails (main + secondary)

---

## 🔽 Using Bottom Sheets

### Example: Post Actions Menu

**Create the Sheet State:**
```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostActionsBottomSheet(
    postId: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    
    PlantModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        BottomSheetHeader(
            title = "Post Actions",
            onCloseClick = onDismiss
        )
        
        BottomSheetSection {
            BottomSheetItem(
                icon = Icons.Default.Share,
                text = "Share",
                onClick = { /* Share action */ }
            )
            
            BottomSheetItem(
                icon = Icons.Default.Link,
                text = "Copy Link",
                onClick = { /* Copy link */ }
            )
            
            BottomSheetDivider()
            
            BottomSheetItem(
                icon = Icons.Default.Report,
                text = "Report",
                onClick = { /* Report */ },
                destructive = true
            )
            
            BottomSheetItem(
                icon = Icons.Default.Delete,
                text = "Delete",
                onClick = { /* Delete */ },
                destructive = true
            )
        }
    }
}
```

**Usage in Screen:**
```kotlin
var showBottomSheet by remember { mutableStateOf(false) }

// Trigger button
IconButton(onClick = { showBottomSheet = true }) {
    Icon(Icons.Default.MoreVert, "More options")
}

// Bottom sheet
if (showBottomSheet) {
    PostActionsBottomSheet(
        postId = postId,
        onDismiss = { showBottomSheet = false }
    )
}
```

---

## 💬 Using Dialogs

### Example: Delete Confirmation

**Old Way (Custom):**
```kotlin
if (showDeleteDialog) {
    AlertDialog(
        onDismissRequest = { showDeleteDialog = false },
        title = { Text("Delete Post?") },
        text = { Text("This action cannot be undone") },
        confirmButton = {
            TextButton(onClick = { /* delete */ }) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = { showDeleteDialog = false }) {
                Text("Cancel")
            }
        }
    )
}
```

**New Way (PlantDialog):**
```kotlin
if (showDeleteDialog) {
    ConfirmationDialog(
        title = "Delete Post?",
        message = "This action cannot be undone",
        onConfirm = {
            // Delete action
            viewModel.deletePost(postId)
        },
        onDismiss = { showDeleteDialog = false },
        icon = Icons.Default.Delete,
        confirmText = "Delete",
        dismissText = "Cancel",
        destructive = true  // Red styling for dangerous action
    )
}
```

### Example: Error Message

```kotlin
if (error != null) {
    ErrorDialog(
        title = "Upload Failed",
        message = error ?: "An unexpected error occurred",
        onDismiss = { error = null },
        icon = Icons.Default.Error
    )
}
```

### Example: Success Message

```kotlin
if (success) {
    SuccessDialog(
        title = "Post Created!",
        message = "Your sprout has been shared with the community",
        onDismiss = {
            success = false
            navController.popBackStack()
        },
        icon = Icons.Default.CheckCircle
    )
}
```

---

## 🔍 Using Search Bar

### Example: Explore Screen

**Before:**
```kotlin
OutlinedTextField(
    value = searchQuery,
    onValueChange = { searchQuery = it },
    placeholder = { Text("Search plants...") },
    leadingIcon = {
        Icon(Icons.Default.Search, null)
    }
)
```

**After:**
```kotlin
var searchQuery by remember { mutableStateOf("") }
var searchActive by remember { mutableStateOf(false) }
val recentSearches = remember { mutableStateListOf<String>() }

PlantSearchBar(
    query = searchQuery,
    onQueryChange = { searchQuery = it },
    onSearch = { query ->
        // Perform search
        recentSearches.add(0, query)
        searchActive = false
        navController.navigate(Screen.SearchResults.createRoute(query))
    },
    active = searchActive,
    onActiveChange = { searchActive = it },
    placeholder = "Search plants...",
    recentSearches = recentSearches.take(5),
    onRecentSearchClick = { query ->
        searchQuery = query
    },
    onClearRecentSearches = {
        recentSearches.clear()
    }
)
```

---

## 🏷️ Using Chips

### Example: Filter Chips

```kotlin
ChipGroup {
    PlantFilterChip(
        label = "All",
        selected = selectedFilter == "all",
        onClick = { selectedFilter = "all" }
    )
    
    PlantFilterChip(
        label = "Following",
        selected = selectedFilter == "following",
        onClick = { selectedFilter = "following" }
    )
    
    PlantFilterChip(
        label = "Popular",
        selected = selectedFilter == "popular",
        onClick = { selectedFilter = "popular" },
        leadingIcon = Icons.Default.TrendingUp
    )
}
```

### Example: Input Chips (Tags)

```kotlin
val tags = remember { mutableStateListOf("gardening", "succulents") }

ChipRow {
    tags.forEach { tag ->
        PlantInputChip(
            label = tag,
            onDismiss = { tags.remove(tag) }
        )
    }
}
```

---

## 📊 Using Progress Indicators

### Example: Upload Progress

```kotlin
if (uploadProgress > 0f) {
    ProgressCard(
        fileName = imageFile.name,
        progress = uploadProgress,
        subtitle = "Uploading...",
        onCancel = {
            uploadJob?.cancel()
            uploadProgress = 0f
        }
    )
}
```

### Example: Linear Progress

```kotlin
PlantLinearProgressIndicator(
    progress = downloadProgress,
    modifier = Modifier.fillMaxWidth()
)
```

---

## 🔔 Using Badges

### Example: Notification Badge on Icon

```kotlin
PlantBadgedBox(
    badge = {
        if (notificationCount > 0) {
            CountBadge(count = notificationCount)
        }
    }
) {
    Icon(
        imageVector = Icons.Default.Notifications,
        contentDescription = "Notifications"
    )
}
```

### Example: Status Badge

```kotlin
Box {
    AsyncImage(
        model = user.profilePictureUrl,
        contentDescription = null,
        modifier = Modifier.size(48.dp).clip(CircleShape)
    )
    
    StatusBadge(
        isOnline = user.isOnline,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .offset(x = (-2).dp, y = (-2).dp)
    )
}
```

---

## ♿ Using Accessibility Modifiers

### Example: Custom Button

**Before:**
```kotlin
Box(
    modifier = Modifier.clickable { onClick() }
) {
    Text("Click me")
}
```

**After:**
```kotlin
Box(
    modifier = Modifier.semanticButton(
        label = "Create new post",
        onClick = onClick,
        enabled = true
    )
) {
    Text("Click me")
}
```

### Example: Expandable Section

```kotlin
Column(
    modifier = Modifier.semanticExpandable(
        label = "Show more details",
        expanded = isExpanded,
        onToggle = { isExpanded = !isExpanded }
    )
) {
    // Content
}
```

---

## 📐 Using Adaptive Helpers

### Example: Responsive Grid

```kotlin
val columnCount = getAdaptiveColumnCount()  // 2 on phone, 3 on tablet, 4 on desktop

LazyVerticalGrid(
    columns = GridCells.Fixed(columnCount),
    contentPadding = getAdaptivePadding()
) {
    items(posts) { post ->
        PostCard(post)
    }
}
```

### Example: Conditional Layout

```kotlin
if (shouldUseNavigationRail()) {
    // Tablet layout
    Row {
        NavigationRail()
        Content()
    }
} else {
    // Phone layout
    Column {
        TopBar()
        Content()
        BottomBar()
    }
}
```

---

## 🎨 Using Menu Components

### Example: Dropdown Menu

```kotlin
var expanded by remember { mutableStateOf(false) }

Box {
    IconButton(onClick = { expanded = true }) {
        Icon(Icons.Default.MoreVert, "More")
    }
    
    PlantDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false }
    ) {
        PlantDropdownMenuItem(
            text = "Edit",
            onClick = {
                expanded = false
                onEdit()
            },
            leadingIcon = Icons.Default.Edit
        )
        
        MenuDivider()
        
        PlantDropdownMenuItem(
            text = "Delete",
            onClick = {
                expanded = false
                showDeleteDialog = true
            },
            leadingIcon = Icons.Default.Delete,
            destructive = true
        )
    }
}
```

---

## 🔄 Migration Priority

### High Priority (Do First):
1. ✅ **MainScaffold** → AdaptiveMainScaffold (Better UX on tablets)
2. ✅ **Action Menus** → PlantModalBottomSheet (Modern Material 3)
3. ✅ **Confirmations** → ConfirmationDialog (Consistent design)
4. ✅ **Search** → PlantSearchBar (Better search UX)

### Medium Priority:
5. **Filters** → PlantFilterChip (Cleaner UI)
6. **Progress** → ProgressCard (Better feedback)
7. **Badges** → PlantBadge (Visual indicators)

### Low Priority:
8. **Dividers** → PlantDivider (Visual polish)
9. **Accessibility** → Semantic modifiers (Inclusive design)

---

## 🧪 Testing Checklist

After integrating components:

### Phone (Compact):
- [ ] Bottom navigation works
- [ ] Dialogs appear correctly
- [ ] Bottom sheets slide up smoothly
- [ ] Search bar expands properly
- [ ] Touch targets are 48dp minimum

### Tablet (Medium):
- [ ] Navigation rail appears
- [ ] Extended FAB shows
- [ ] Multi-column grids work
- [ ] Content uses full width
- [ ] Dialogs are centered

### Desktop (Expanded):
- [ ] Dual navigation rails (if implemented)
- [ ] Content has max width
- [ ] Dialogs are reasonable size
- [ ] Keyboard navigation works

### Accessibility:
- [ ] Screen reader announces all elements
- [ ] Buttons have descriptive labels
- [ ] Headings are properly marked
- [ ] Live regions update correctly
- [ ] Keyboard navigation works

---

## 📝 Example Screen Migration

See the examples in the next sections for complete screen updates:
- HomeScreen → With bottom sheets
- CreatePostScreen → With dialogs and progress
- ExploreScreen → With search bar and chips
- ProfileScreen → With menus and badges

---

## 🆘 Troubleshooting

### Bottom Sheet Not Showing:
```kotlin
// Make sure to use @OptIn(ExperimentalMaterial3Api::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyScreen() {
    // Your code
}
```

### Navigation Rail Not Appearing:
```kotlin
// Check if Material 3 Adaptive dependency is added
// Verify in app/build.gradle.kts:
implementation(libs.androidx.compose.material3.adaptive)
```

### Badge Not Visible:
```kotlin
// Ensure badgeCount is set correctly
NavigationItem(
    route = "messages",
    label = "Messages",
    selectedIcon = Icons.Filled.Message,
    unselectedIcon = Icons.Outlined.Message,
    badgeCount = unreadCount,  // Not null
    hasBadge = unreadCount > 0  // Must be true
)
```

---

**Happy Integrating! 🚀**

For more examples, check the newly created component files in `ui/components/`.
