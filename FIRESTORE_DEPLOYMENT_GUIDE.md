# Firestore Security Rules - Deployment Guide

## Overview
Your Firestore security rules have been updated with enhanced security, proper validation, and support for real-time data synchronization.

## Files Updated

### 1. `firestore.rules` ✅
**Improvements Made:**
- **User Collection:**
  - Added proper validation for all fields (plantsGrown, plantsLiked, interests, etc.)
  - Enforced size limits: max 50 plants grown/liked, 20 interests
  - Protected immutable fields (id, email, createdAt)
  - Prevented users from self-verifying
  - Added timestamp validation
  - Improved follower/following subcollection security

- **Posts Collection:**
  - Added validation for all required fields
  - Enforced content length limits (0-500 characters)
  - Protected counters from manipulation
  - Added soft-delete support with `isDeleted` flag
  - Improved likes and comments subcollection rules
  - Added proper timestamp validation

- **Conversations Collection:**
  - Changed `participants` to `participantIds` for consistency
  - Added proper E2EE validation
  - Protected participant list from modification
  - Improved message creation validation
  - Added support for read receipts and reactions

- **General Security:**
  - All operations require authentication
  - Field-level validation for data integrity
  - Prevention of privilege escalation
  - Proper timestamp and type checking

### 2. `storage.rules` ✅
Already well-configured with:
- Proper authentication checks
- File type validation (images/videos)
- Size limits (5MB images, 50MB videos)
- Owner-only access controls

### 3. `firebase.json` (NEW) ✅
Created Firebase configuration file for easy deployment

### 4. `firestore.indexes.json` (NEW) ✅
Created composite indexes for optimal query performance

## Deployment Steps

### Option 1: Deploy via Firebase CLI (Recommended)

1. **Install Firebase CLI** (if not already installed):
   ```bash
   npm install -g firebase-tools
   ```

2. **Login to Firebase**:
   ```bash
   firebase login
   ```

3. **Initialize Firebase** (if not already done):
   ```bash
   firebase init
   ```
   - Select your project
   - Choose Firestore and Storage
   - Accept the default files (firestore.rules, storage.rules)

4. **Deploy the Rules**:
   ```bash
   firebase deploy --only firestore:rules,storage:rules
   ```

5. **Deploy the Indexes**:
   ```bash
   firebase deploy --only firestore:indexes
   ```

### Option 2: Deploy via Firebase Console

1. **Deploy Firestore Rules:**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Select your project: **PlantSpace**
   - Navigate to **Firestore Database** > **Rules**
   - Copy the entire contents of `firestore.rules`
   - Paste into the editor
   - Click **Publish**

2. **Deploy Storage Rules:**
   - Navigate to **Storage** > **Rules**
   - Copy the entire contents of `storage.rules`
   - Paste into the editor
   - Click **Publish**

3. **Create Indexes:**
   - Navigate to **Firestore Database** > **Indexes**
   - Click **Add Index**
   - For each index in `firestore.indexes.json`, create manually:

   **Index 1: Posts by isDeleted and timestamp**
   - Collection ID: `posts`
   - Fields: 
     - `isDeleted` (Ascending)
     - `timestamp` (Descending)
   - Query scope: Collection

   **Index 2: Posts by Author**
   - Collection ID: `posts`
   - Fields:
     - `authorId` (Ascending)
     - `isDeleted` (Ascending)
     - `timestamp` (Descending)
   - Query scope: Collection

   **Index 3: Conversations**
   - Collection ID: `conversations`
   - Fields:
     - `participantIds` (Array-contains)
     - `lastMessageTimestamp` (Descending)
   - Query scope: Collection

   **Index 4: Notifications**
   - Collection ID: `notifications`
   - Fields:
     - `recipientId` (Ascending)
     - `timestamp` (Descending)
   - Query scope: Collection

   *(Continue for all indexes listed in firestore.indexes.json)*

## Testing Your Rules

### Local Testing with Emulators (Recommended)

1. **Start Firebase Emulators**:
   ```bash
   firebase emulators:start
   ```

2. **Access Emulator UI**:
   - Open: http://localhost:4000
   - Test your rules interactively
   - View Firestore, Auth, and Storage data

3. **Run in App**:
   - Update your app to connect to emulators (for development)
   - Add to your app initialization:
   ```kotlin
   // For development only
   FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8080)
   FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099)
   FirebaseStorage.getInstance().useEmulator("10.0.2.2", 9199)
   ```

### Production Testing

1. Deploy rules to production
2. Test with your app in production mode
3. Monitor Firestore logs for denied requests:
   - Firebase Console > Firestore Database > Usage tab
   - Check for security rule denials

## Important Security Notes

### ✅ Security Features Enabled:
- **Authentication Required:** All read/write operations require authentication
- **Owner-Only Access:** Users can only modify their own data
- **Field Validation:** All fields are validated for type, size, and format
- **Immutable Fields:** Critical fields cannot be changed after creation
- **Rate Limiting:** List sizes are limited to prevent abuse
- **Anti-Tampering:** Users cannot self-verify or manipulate counters directly
- **E2EE Support:** Messages remain encrypted with proper validation

### ⚠️ Data Model Requirements:
Your app code must match these field requirements:

**User Document:**
```kotlin
data class User(
    val id: String,
    val username: String,      // Must match: ^[a-z0-9_]{3,20}$
    val email: String,
    val fullName: String,      // 2-50 characters
    val bio: String = "",      // Max 150 characters
    val location: String = "", // Max 100 characters
    val website: String = "",  // Max 200 characters
    val plantsGrown: List<String> = emptyList(),  // Max 50 items
    val plantsLiked: List<String> = emptyList(),  // Max 50 items
    val interests: List<String> = emptyList(),    // Max 20 items
    val createdAt: Long,       // Timestamp
    val lastActive: Long,      // Timestamp
    val isProfileComplete: Boolean = false,
    val isVerified: Boolean = false  // Cannot be self-set
)
```

**Post Document:**
```kotlin
data class Post(
    val id: String,
    val authorId: String,
    val content: String,       // 1-500 characters
    val timestamp: Long,
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val hashtags: List<String> = emptyList(),  // Max 10
    val imageUrls: List<String> = emptyList(), // Max 4
    val isDeleted: Boolean = false
)
```

## Rollback Instructions

If you encounter issues after deployment:

1. **Via Firebase Console:**
   - Go to Firestore Database > Rules
   - Click "Version History"
   - Select previous working version
   - Click "Restore"

2. **Via Firebase CLI:**
   - Keep a backup of your old rules
   - Restore from backup:
   ```bash
   # Restore old rules
   cp firestore.rules.backup firestore.rules
   firebase deploy --only firestore:rules
   ```

## Performance Monitoring

After deployment, monitor:

1. **Firestore Usage:**
   - Firebase Console > Firestore Database > Usage
   - Check read/write counts
   - Monitor denied requests

2. **Index Performance:**
   - Firebase Console > Firestore Database > Indexes
   - Ensure all indexes show "Enabled" status
   - Monitor for "Index recommended" warnings

3. **App Performance:**
   - Test real-time updates work correctly
   - Verify authentication flows
   - Check data sync across devices

## Support & Troubleshooting

### Common Issues:

**Issue:** "Missing or insufficient permissions"
- **Solution:** Ensure user is authenticated before accessing data

**Issue:** "Index not found for query"
- **Solution:** Deploy the indexes from `firestore.indexes.json`

**Issue:** "Field validation failed"
- **Solution:** Check that your app data matches the validation rules

**Issue:** "Cannot update immutable field"
- **Solution:** Don't attempt to modify id, email, or createdAt fields

## Next Steps

1. ✅ Deploy the updated rules
2. ✅ Deploy the indexes
3. ✅ Test with Firebase Emulators locally
4. ✅ Deploy to production
5. ✅ Monitor for any security rule denials
6. ✅ Update your app code if needed to match field requirements

---

**Last Updated:** November 16, 2025
**Rules Version:** 2.0
**Compatible with:** PlantSpace App v1.0+
