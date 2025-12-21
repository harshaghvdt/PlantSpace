# 🌱 PlantSpace

A plant-themed social media app built with Jetpack Compose and Material 3 Expressive design.

![Status](https://img.shields.io/badge/Status-In%20Development-yellow)
![Platform](https://img.shields.io/badge/Platform-Android-green)
![Compose](https://img.shields.io/badge/Compose-1.6.0-blue)

## 🌿 About

**PlantSpace** is a social network inspired by the world of plants. Connect with plant lovers, share your green journey, and grow your social garden!

### Plant Terminology
- **Sprout** - Post
- **Water** 💧 - Like
- **Fertilize** 🌱 - Comment  
- **Propagate** 🌿 - Share
- **Plant** 🪴 - Follow
- **Garden** - Followers
- **Seeds Planted** - Following
- **Greenhouse** - Feed

## ✨ Features

- ✅ **Text-based posts** with optional image attachments
- ✅ **Networking** - Follow users and build your garden
- ✅ **Hashtag search** - Discover content by topics
- ✅ **1:1 Chat** - Direct messaging with other plant lovers
- ✅ **Material 3 Expressive** - Beautiful, modern UI with micro-animations
- ✅ **Plant Theme** - Natural color palette (greens, browns, earthy tones)

## 🎨 Design

### Color Palette

**Light Mode:**
- 🍃 Leaf Green (#4CAF50)
- 🌰 Earth Brown (#795548)
- 🌸 Blossom Orange (#FFB74D)
- 🌾 Cream Background (#F5F5DC)

**Dark Mode:**
- 🌲 Forest Green (#66BB6A)
- 🪵 Bark Brown (#8D6E63)
- 🌑 Soil Dark (#1B1B1B)

### Material 3 Expressive
- Smooth transitions and animations
- Elevated surfaces with dynamic elevation
- Custom shaped components (rounded capsules)
- Typography optimized for readability

## 🏗️ Tech Stack

- **Kotlin** - Primary language
- **Jetpack Compose** - Modern UI toolkit
- **Material 3** - Design system
- **Navigation Compose** - Type-safe navigation
- **ViewModel** - MVVM architecture
- **Coroutines** - Asynchronous programming
- **Coil** - Image loading
- **DataStore** - Preferences storage

## 📦 Project Structure

```
app/src/main/java/in/theplantsprouts/plantspace/
├── data/
│   ├── model/          # Data classes (User, Post, Message)
│   ├── repository/     # Data repositories
│   └── local/          # Mock data providers
├── ui/
│   ├── theme/          # Colors, Typography, Theme
│   ├── components/     # Reusable composables
│   ├── navigation/     # Navigation setup
│   └── screens/        # All screen composables
│       ├── auth/       # Authentication screens
│       ├── home/       # Home feed
│       ├── explore/    # Explore screen
│       ├── profile/    # Profile screen
│       ├── post/       # Create post
│       ├── messages/   # Chat screens
│       ├── bookmarks/  # Bookmarks
│       ├── notifications/
│       └── settings/
├── viewmodel/          # ViewModels
└── util/               # Helper functions
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 11 or higher
- Android SDK 29+
- Gradle 8.0+

### Installation

1. Clone the repository
```bash
git clone https://github.com/yourusername/plantspace.git
```

2. Open in Android Studio
   - File → Open → Select `plantspace` folder

3. Sync Gradle files
   - Should happen automatically, or click "Sync Now"

4. Run the app
   - Select a device/emulator
   - Click Run (Shift + F10)

## 📱 Current Status

### ✅ Completed
- [x] Project setup and architecture
- [x] Plant-themed Material 3 design system
- [x] Navigation with animated transitions
- [x] Welcome screen with animations
- [x] Login screen with validation
- [x] Signup screen with validation  
- [x] Forgot password screen
- [x] Data models (User, Post, Message, Notification)
- [x] Reusable UI components

### 🚧 In Progress
- [ ] Custom navigation bars (top + bottom capsule)
- [ ] Home feed with post cards
- [ ] Profile screen
- [ ] Create post functionality
- [ ] Messages/Chat screens
- [ ] Search with hashtags
- [ ] ViewModels and data layer
- [ ] Full app integration

## 📸 Screenshots

*Coming soon after UI implementation*

## 🛠️ Development

### Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Run tests
./gradlew test

# Check code style
./gradlew ktlintCheck
```

### Key Files

- `MainActivity.kt` - App entry point
- `PlantSpaceNavGraph.kt` - Navigation setup
- `Theme.kt` - Material 3 theme configuration
- `Color.kt` - Plant-themed color palette
- `DEVELOPMENT_PROGRESS.md` - Detailed progress log

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👨‍💻 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)

## 🙏 Acknowledgments

- Material Design 3 guidelines
- Jetpack Compose documentation
- Plant emoji contributors 🌱

---

*Made with 🌿 and ☕*
