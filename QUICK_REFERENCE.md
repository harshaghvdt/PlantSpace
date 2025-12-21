# Premium Navigation - Quick Reference

## 🎯 Quick Start

### Using in Your Screen
```kotlin
@Composable
fun YourScreen(navController: NavController) {
    MainScaffold(
        navController = navController,
        currentTab = "Home",  // "Home", "Explore", "Messages", "Profile"
        currentRoute = Screen.Home.route,
        enableGestureNavigation = true  // Enable swipe navigation
    ) { paddingValues ->
        // Your content here
    }
}
```

## 🎨 Key Components

### 1. Top Bar Features
- **Left Icons**: Home, Explore
- **Center**: Glowing animated capsule with tab name
- **Right Icons**: Messages, Profile
- **Auto Features**: Haptic feedback, scale animations, badges

### 2. Floating Capsule
- **Position**: Bottom-right corner
- **Main Button**: Create Post (with particle glow)
- **Menu Button**: Expands to show Notifications, Bookmarks, Settings
- **Auto Features**: Rotation, staggered animations, badges

### 3. Gestures
- **Swipe Right**: Previous tab
- **Swipe Left**: Next tab
- **Visual Feedback**: Content translates with your finger
- **Snap-back**: If swipe incomplete

## 🔊 Feedback System

### Haptic
```kotlin
val haptic = rememberHapticFeedback()
haptic.softHaptic()    // Icon taps
haptic.lightHaptic()   // Menu expand
haptic.mediumHaptic()  // Tab switch
```

### Sound
```kotlin
val sound = rememberSoundFeedback()
sound.playTapSound()   // Icon clicks
sound.playSwipeSound() // Tab transitions
sound.playChimeSound() // Menu/actions
```

## 📋 Tab Order (for gestures)
```
Home → Explore → Messages → Profile
  ↑                             ↓
  └─────────────────────────────┘
```

## 🎭 Animation Specs

| Element | Duration | Easing |
|---------|----------|--------|
| Icon Scale | 150-200ms | Spring (medium bouncy) |
| Tab Switch | 180-220ms | Cubic bezier |
| Menu Expand | 200ms | Spring |
| Glow Pulse | 200ms in, 300ms out | Tween |
| Particle Burst | 150ms + 400ms fade | Tween |

## 🎨 When to Disable Gestures

```kotlin
// Detail screens, scrollable content, etc.
MainScaffold(
    // ...
    enableGestureNavigation = false  // Disable gestures
) { paddingValues ->
    ScrollableContent()
}
```

## 🔧 Common Patterns

### Standard Screen
```kotlin
MainScaffold(
    navController = navController,
    currentTab = "Home",
    currentRoute = Screen.Home.route
) { paddingValues ->
    LazyColumn(
        modifier = Modifier.padding(paddingValues)
    ) {
        // Your items
    }
}
```

### With Badges
```kotlin
MainScaffold(
    navController = navController,
    currentTab = "Messages",
    currentRoute = Screen.Messages.route,
    unreadMessageCount = 5,     // Shows badge on Messages icon
    notificationCount = 12      // Shows badge in menu
) { paddingValues ->
    // Content
}
```

### Hide Floating Capsule
```kotlin
val isScrolled = remember { mutableStateOf(false) }

MainScaffold(
    navController = navController,
    currentTab = "Home",
    currentRoute = Screen.Home.route,
    isBottomBarVisible = !isScrolled.value  // Hide on scroll
) { paddingValues ->
    // Content
}
```

## 🎯 Screen Types

### Main Navigation Screens (with gestures)
- HomeScreen ✅
- ExploreScreen ✅
- MessagesScreen ✅
- ProfileScreen (current user) ✅

### Detail Screens (no bottom nav)
- PostDetailScreen
- ChatDetailScreen
- EditProfileScreen
- SettingsScreen
- etc.

## 📝 Remember

- ✅ **Top bar is always visible** on main screens
- ✅ **Floating capsule replaces bottom nav** completely
- ✅ **Gestures work best** on main navigation screens
- ✅ **Haptic requires** VIBRATE permission (already added)
- ✅ **Animations are** GPU-accelerated by default
- ✅ **Theme transitions** are automatic

## 🚀 Performance Tips

1. Use `enableGestureNavigation = false` for heavy screens
2. Haptic/sound managers auto-dispose (no manual cleanup)
3. All animations optimized for 60fps minimum
4. Badge counts update reactively

## 🐛 Quick Fixes

**Gestures not working?**
- Check `enableGestureNavigation = true`
- Ensure you're on a main tab screen

**No haptic feedback?**
- Test on real device (emulator may not support)
- Check device haptic settings

**Floating capsule covering content?**
- Add bottom padding to your content
- Or use `isBottomBarVisible = false` when needed

---

**Full Docs**: See `PREMIUM_NAVIGATION_IMPLEMENTATION.md`  
**Summary**: See `IMPLEMENTATION_SUMMARY.md`
