# 🔥 Firebase Setup Guide for PlantSpace

## Overview
This guide will help you set up Firebase for PlantSpace with Firestore, Storage, and Authentication.

---

## 📋 Prerequisites

1. **Firebase Account**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Sign in with Google account

2. **Android Studio**
   - Project already open
   - Connected to internet

---

## 🚀 Step-by-Step Setup

### 1. Create Firebase Project

1. Go to Firebase Console
2. Click **"Add project"**
3. Enter project name: **"PlantSpace"**
4. Enable/Disable Google Analytics (optional)
5. Click **"Create project"**

---

### 2. Add Android App to Firebase

1. In Firebase Console, click **"Add app"** → Android icon
2. Enter package name: `in.theplantsprouts.plantspace`
3. Enter app nickname: **PlantSpace Android**
4. Enter SHA-1 (optional for now)
5. Click **"Register app"**
6. Download `google-services.json`
7. Place file in: `app/google-services.json`

---

### 3. Add Firebase Dependencies

#### Update `build.gradle.kts` (Project level)

```kotlin
plugins {
    id("com.google.gms.google-services") version "4.4.0" apply false
}

buildscript {
    dependencies {
        classpath("com.google.gms:google-services:4.4.0")
    }
}
```

#### Update `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services") // Add this
}

dependencies {
    // Existing dependencies...
    
    // Firebase BOM (Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    
    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth-ktx")
    
    // Firestore
    implementation("com.google.firebase:firebase-firestore-ktx")
    
    // Cloud Storage
    implementation("com.google.firebase:firebase-storage-ktx")
    
    // Firebase Analytics (optional)
    implementation("com.google.firebase:firebase-analytics-ktx")
    
    // Coroutines for Firebase
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
}
```

---

### 4. Enable Authentication

1. In Firebase Console → **Authentication**
2. Click **"Get started"**
3. Click **"Sign-in method"** tab
4. Enable **"Email/Password"**
5. Save

---

### 5. Create Firestore Database

1. In Firebase Console → **Firestore Database**
2. Click **"Create database"**
3. Choose **"Start in test mode"** (we'll add rules next)
4. Select location (choose closest to users)
5. Click **"Enable"**

---

### 6. Deploy Firestore Rules

#### Option A: Firebase Console
1. Go to **Firestore Database** → **Rules** tab
2. Copy content from `firestore.rules`
3. Paste into editor
4. Click **"Publish"**

#### Option B: Firebase CLI
```bash
firebase deploy --only firestore:rules
```

---

### 7. Create Storage Bucket

1. In Firebase Console → **Storage**
2. Click **"Get started"**
3. Choose **"Start in test mode"**
4. Select location (same as Firestore)
5. Click **"Done"**

---

### 8. Deploy Storage Rules

#### Option A: Firebase Console
1. Go to **Storage** → **Rules** tab
2. Copy content from `storage.rules`
3. Paste into editor
4. Click **"Publish"**

#### Option B: Firebase CLI
```bash
firebase deploy --only storage:rules
```

---

## 🔒 Security Rules Explanation

### Firestore Rules (`firestore.rules`)

Our rules implement:

#### **Users Collection**
- ✅ Anyone authenticated can read profiles (public social media)
- ✅ Only owner can update their profile
- ✅ Validates email format, username format
- ✅ Enforces character limits (bio, name, location)

#### **Posts Collection**
- ✅ Anyone authenticated can read posts
- ✅ Only author can update/delete their posts
- ✅ Validates content length (max 500 chars)
- ✅ Limits hashtags (max 10) and images (max 4)
- ✅ Like/Comment subcollections protected

#### **Messages Collection**
- ✅ Only conversation participants can read messages
- ✅ Only sender can create/update their messages
- ✅ Validates message length (max 1000 chars)
- ✅ Enforces 1:1 conversations (2 participants)

#### **Notifications Collection**
- ✅ Only recipient can read their notifications
- ✅ Only recipient can mark as read/delete

#### **Bookmarks Collection**
- ✅ Private - only owner can access

---

### Storage Rules (`storage.rules`)

Our rules implement:

#### **Profile Pictures**
- ✅ Anyone can view (public profiles)
- ✅ Only owner can upload/update
- ✅ Max 5MB per image
- ✅ Only image formats (JPEG, PNG, WebP, HEIC)

#### **Post Images**
- ✅ Anyone authenticated can view
- ✅ Only post author can upload
- ✅ Max 5MB per image
- ✅ Path: `/posts/{userId}/{postId}/{fileName}`

#### **Message Attachments**
- ✅ Only conversation participants can view
- ✅ Only sender can upload
- ✅ Images: max 5MB, Videos: max 50MB
- ✅ Path: `/messages/{senderId}/{conversationId}/{fileName}`

---

## 📊 Firestore Data Structure

### Recommended Collections

```
firestore/
├── users/
│   ├── {userId}/
│   │   ├── id: string
│   │   ├── username: string
│   │   ├── email: string
│   │   ├── fullName: string
│   │   ├── bio: string
│   │   ├── location: string
│   │   ├── profileImageUrl: string
│   │   ├── coverImageUrl: string
│   │   ├── isVerified: boolean
│   │   ├── followers: number
│   │   ├── following: number
│   │   ├── sprouts: number
│   │   ├── createdAt: timestamp
│   │   ├── followers/ (subcollection)
│   │   ├── following/ (subcollection)
│   │   └── blocked/ (subcollection)
│
├── posts/
│   ├── {postId}/
│   │   ├── id: string
│   │   ├── authorId: string
│   │   ├── content: string
│   │   ├── imageUrls: array
│   │   ├── hashtags: array
│   │   ├── location: string
│   │   ├── likes: number
│   │   ├── comments: number
│   │   ├── shares: number
│   │   ├── timestamp: timestamp
│   │   ├── likes/ (subcollection)
│   │   └── comments/ (subcollection)
│
├── conversations/
│   ├── {conversationId}/
│   │   ├── id: string
│   │   ├── participants: array [userId1, userId2]
│   │   ├── lastMessage: map
│   │   ├── lastMessageTime: timestamp
│   │   ├── unreadCount: map {userId: count}
│   │   └── timestamp: timestamp
│
├── messages/
│   ├── {messageId}/
│   │   ├── id: string
│   │   ├── conversationId: string
│   │   ├── senderId: string
│   │   ├── content: string
│   │   ├── imageUrl: string (optional)
│   │   ├── timestamp: timestamp
│   │   ├── isRead: boolean
│   │   └── participants: array
│
├── notifications/
│   ├── {notificationId}/
│   │   ├── id: string
│   │   ├── recipientId: string
│   │   ├── type: string (follow, like, comment, etc.)
│   │   ├── userId: string (who triggered it)
│   │   ├── postId: string (optional)
│   │   ├── content: string
│   │   ├── timestamp: timestamp
│   │   └── isRead: boolean
│
├── bookmarks/
│   ├── {userId}/
│   │   └── posts/ (subcollection)
│
├── hashtags/
│   ├── {hashtagName}/
│   │   ├── name: string
│   │   ├── count: number
│   │   └── trending: boolean
│
└── userSettings/
    ├── {userId}/
    │   ├── darkMode: boolean
    │   ├── notifications: boolean
    │   └── language: string
```

---

## 🗄️ Storage Structure

```
storage/
├── users/
│   ├── {userId}/
│   │   ├── profile/
│   │   │   └── {fileName}.jpg
│   │   └── cover/
│   │       └── {fileName}.jpg
│
├── posts/
│   ├── {userId}/
│   │   └── {postId}/
│   │       ├── image1.jpg
│   │       ├── image2.jpg
│   │       └── image3.jpg
│
├── messages/
│   ├── {senderId}/
│   │   └── {conversationId}/
│   │       ├── images/
│   │       │   └── {fileName}.jpg
│   │       └── {fileName}.jpg
│
└── temp/
    └── {userId}/
        └── {fileName}.jpg
```

---

## 🔐 Testing Security Rules

### Firestore Rules Testing

In Firebase Console:
1. Go to **Firestore Database** → **Rules** tab
2. Click **"Rules Playground"**
3. Test read/write operations

Example tests:
```javascript
// Test reading user profile
read /users/user123
authenticated: true

// Test creating post
write /posts/post123
authenticated: true
data: {
  authorId: "user123",
  content: "My new plant!",
  timestamp: now()
}

// Test reading other user's messages (should fail)
read /messages/message123
authenticated: true
// Should fail if not participant
```

### Storage Rules Testing

In Firebase Console:
1. Go to **Storage** → **Rules** tab
2. Click **"Rules Playground"**

Example tests:
```javascript
// Test uploading profile picture
write /users/user123/profile/avatar.jpg
authenticated: true
size: 2000000 // 2MB
contentType: "image/jpeg"

// Test uploading large file (should fail)
write /users/user123/profile/avatar.jpg
authenticated: true
size: 10000000 // 10MB (should fail - max 5MB)
```

---

## 🛠️ Initialize Firebase in App

Create `FirebaseConfig.kt`:

```kotlin
package `in`.theplantsprouts.plantspace.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

object FirebaseConfig {
    val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }
    
    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }
    
    val storage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance()
    }
}
```

---

## ✅ Verification Checklist

After setup, verify:

- [ ] `google-services.json` in `app/` folder
- [ ] Firebase dependencies added
- [ ] Gradle sync successful
- [ ] Authentication enabled in Firebase Console
- [ ] Firestore database created
- [ ] Firestore rules deployed
- [ ] Storage bucket created
- [ ] Storage rules deployed
- [ ] Test authentication works
- [ ] Test Firestore read/write
- [ ] Test Storage upload

---

## 🔧 Troubleshooting

### Common Issues

#### 1. **Gradle Sync Failed**
```
Could not find com.google.gms:google-services
```
**Solution:** Add Google services plugin to project-level `build.gradle.kts`

#### 2. **Authentication Failed**
```
FirebaseAuth.getInstance() returns null
```
**Solution:** Check `google-services.json` is in correct location

#### 3. **Permission Denied**
```
Missing or insufficient permissions
```
**Solution:** Check Firestore/Storage rules are deployed

#### 4. **Rules Syntax Error**
```
Rules compilation error
```
**Solution:** Validate rules in Firebase Console before publishing

---

## 📱 Testing with Emulator

For development, use Firebase Emulators:

```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login
firebase login

# Initialize emulators
firebase init emulators

# Start emulators
firebase emulators:start
```

In your app:
```kotlin
// Use emulators for development
if (BuildConfig.DEBUG) {
    FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099)
    FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8080)
    FirebaseStorage.getInstance().useEmulator("10.0.2.2", 9199)
}
```

---

## 🚀 Production Checklist

Before going live:

- [ ] Switch from test mode to production rules
- [ ] Enable App Check for additional security
- [ ] Set up billing alerts
- [ ] Configure daily backup for Firestore
- [ ] Set up error monitoring
- [ ] Test all security rules thoroughly
- [ ] Review Cloud Functions (if any)
- [ ] Set up proper indexes for queries
- [ ] Enable Firebase Performance Monitoring

---

## 📚 Additional Resources

- [Firebase Documentation](https://firebase.google.com/docs)
- [Firestore Security Rules](https://firebase.google.com/docs/firestore/security/get-started)
- [Storage Security Rules](https://firebase.google.com/docs/storage/security)
- [Firebase Best Practices](https://firebase.google.com/docs/firestore/best-practices)

---

## 🎯 Next Steps

1. **Complete Firebase setup** using this guide
2. **Test authentication** with real email/password
3. **Test Firestore** read/write operations
4. **Test Storage** image uploads
5. **Integrate with ViewModels** for state management
6. **Replace mock data** with Firebase data

---

*Last Updated: PlantSpace v1.0*
*Firebase Setup Guide for Android*
