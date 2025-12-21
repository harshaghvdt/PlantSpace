# 🔥 Firebase Deployment Guide - PlantSpace

## 📋 Overview

This guide will help you deploy the updated Firestore Security Rules and Storage Rules for PlantSpace.

**Last Updated:** November 15, 2025  
**Rules Version:** 2.0 (Updated for current app structure)

---

## 🎯 What's Updated

### Firestore Rules Updated:
1. ✅ **User Collection** - Added new fields:
   - `plantsGrown` (list)
   - `plantsLiked` (list)
   - `interests` (list)
   - `website` (string, max 200 chars)
   - `followersCount` (int)
   - `followingCount` (int)
   - `postsCount` (int)
   - `isProfileComplete` (bool)

2. ✅ **Posts Collection** - Updated for author metadata:
   - `authorUsername` (string)
   - `authorName` (string)
   - `authorProfileImage` (string)

3. ✅ **Messages Collection** - E2EE support:
   - `encryptedContent` (string, max 5000 chars)
   - `conversationId` (string)
   - Read receipts support

4. ✅ **Conversations Collection** - E2EE metadata:
   - `encryptionKey` (string)
   - Messages subcollection

### Storage Rules:
- ✅ Already up-to-date
- ✅ Supports profile images, cover images, post images
- ✅ Message attachments with size limits
- ✅ Secure access controls

---

## 🚀 Deployment Steps

### Method 1: Firebase Console (Recommended for First Time)

#### Deploy Firestore Rules:

1. **Open Firebase Console:**
   - Go to https://console.firebase.google.com
   - Select your PlantSpace project

2. **Navigate to Firestore:**
   - Click **Firestore Database** in left sidebar
   - Click **Rules** tab

3. **Copy & Paste Rules:**
   - Open `firestore.rules` file
   - Copy all contents
   - Paste into Firebase Console editor
   - Click **Publish**

4. **Verify Deployment:**
   - Check for "Rules published successfully" message
   - Review the rules in the console

#### Deploy Storage Rules:

1. **Navigate to Storage:**
   - Click **Storage** in left sidebar
   - Click **Rules** tab

2. **Copy & Paste Rules:**
   - Open `storage.rules` file
   - Copy all contents
   - Paste into Firebase Console editor
   - Click **Publish**

3. **Verify Deployment:**
   - Check for success message
   - Review the rules

---

### Method 2: Firebase CLI (For Developers)

#### Prerequisites:
```bash
# Install Firebase CLI (if not installed)
npm install -g firebase-tools

# Login to Firebase
firebase login

# Initialize Firebase in project (if not done)
cd C:\Users\harsh\AndroidStudioProjects\plantspace
firebase init
```

#### Deploy Commands:

```bash
# Deploy only Firestore rules
firebase deploy --only firestore:rules

# Deploy only Storage rules
firebase deploy --only storage:rules

# Deploy both at once
firebase deploy --only firestore:rules,storage:rules

# Deploy everything (rules + functions if any)
firebase deploy
```

#### Verify Deployment:
```bash
# Check deployment status
firebase deploy:status

# View deployed rules
firebase firestore:rules:get
```

---

## 🔐 Security Features

### Firestore Security:

#### User Data Protection:
```javascript
// Users can only modify their own data
allow update: if isOwner(userId)

// Email and createdAt are immutable
&& request.resource.data.email == resource.data.email
&& request.resource.data.createdAt == resource.data.createdAt
```

#### Post Protection:
```javascript
// Only post author can modify/delete
allow update, delete: if isOwner(resource.data.authorId)

// Content size limits enforced
&& request.resource.data.content.size() <= 500
```

#### E2EE Message Protection:
```javascript
// Only participants can read messages
allow read: if request.auth.uid in resource.data.participants

// Encrypted content validation
&& request.resource.data.encryptedContent.size() <= 5000
```

#### Follow System Protection:
```javascript
// Anyone can follow/unfollow
match /followers/{followerId} {
  allow read: if isAuthenticated();
  allow write: if isAuthenticated();
}
```

### Storage Security:

#### Image Size Limits:
- Profile/Post Images: **5MB max**
- Videos: **50MB max**

#### Allowed Formats:
- Images: JPEG, PNG, WebP, HEIC
- Videos: MP4, QuickTime, WebM

#### Access Control:
```javascript
// Only owner can upload profile picture
allow create: if isOwner(userId)
  && isImage()
  && isValidImageSize()
```

---

## 📊 Database Structure

### Collections:

```
firestore/
├── users/
│   ├── {userId}/
│   │   ├── followers/
│   │   │   └── {followerId}
│   │   ├── following/
│   │   │   └── {followingId}
│   │   └── blocked/
│   │       └── {blockedUserId}
│   
├── posts/
│   └── {postId}/
│       ├── likes/
│       │   └── {userId}
│       └── comments/
│           └── {commentId}
│
├── conversations/
│   └── {conversationId}/
│       └── messages/
│           └── {messageId}
│
├── messages/
│   └── {messageId}
│
├── notifications/
│   └── {notificationId}
│
├── bookmarks/
│   └── {userId}/
│       └── posts/
│           └── {postId}
│
├── hashtags/
│   └── {hashtagId}
│
├── userSettings/
│   └── {userId}
│
└── reports/
    └── {reportId}
```

### Storage Structure:

```
storage/
├── users/
│   └── {userId}/
│       ├── profile/
│       │   └── {fileName}
│       └── cover/
│           └── {fileName}
│
├── posts/
│   └── {userId}/
│       └── {postId}/
│           ├── {fileName}
│           └── videos/
│               └── {fileName}
│
├── messages/
│   └── {senderId}/
│       └── {conversationId}/
│           ├── {fileName}
│           └── images/
│               └── {fileName}
│
├── temp/
│   └── {userId}/
│       └── {fileName}
│
└── plants/
    └── {userId}/
        └── {plantId}/
            └── {fileName}
```

---

## 🧪 Testing Rules

### Test Firestore Rules:

```bash
# Install Firebase emulator
firebase init emulators

# Start emulator
firebase emulators:start

# Run tests (create test file first)
npm test
```

### Manual Testing Checklist:

#### User Operations:
- [ ] Create user profile
- [ ] Update own profile
- [ ] Try to update other user's profile (should fail)
- [ ] Read other user profiles
- [ ] Delete own profile

#### Post Operations:
- [ ] Create post with hashtags
- [ ] Like/unlike posts
- [ ] Comment on posts
- [ ] Update own post
- [ ] Try to update other's post (should fail)
- [ ] Delete own post

#### Message Operations:
- [ ] Send encrypted message
- [ ] Read own messages
- [ ] Try to read other's messages (should fail)
- [ ] Update message for read receipt
- [ ] Delete own message

#### Follow Operations:
- [ ] Follow user
- [ ] Unfollow user
- [ ] View followers list
- [ ] View following list

#### Storage Operations:
- [ ] Upload profile picture
- [ ] Upload post image
- [ ] Try to upload >5MB image (should fail)
- [ ] Try to upload wrong format (should fail)
- [ ] Delete own images

---

## ⚠️ Important Notes

### Before Deployment:

1. **Backup Current Rules:**
   ```bash
   # Download current Firestore rules
   firebase firestore:rules:get > firestore.rules.backup
   
   # Download current Storage rules
   firebase storage:rules:get > storage.rules.backup
   ```

2. **Review Changes:**
   - Check all field validations
   - Verify size limits
   - Test with emulator first

3. **Gradual Rollout:**
   - Deploy to staging/test project first
   - Test thoroughly
   - Then deploy to production

### After Deployment:

1. **Monitor Errors:**
   - Check Firebase Console → Firestore → Usage
   - Look for permission denied errors
   - Review error logs

2. **Performance:**
   - Monitor read/write operations
   - Check for rule evaluation time
   - Optimize if needed

3. **Security Audit:**
   - Review access logs
   - Check for unauthorized access attempts
   - Update rules as needed

---

## 🔧 Troubleshooting

### Common Issues:

#### "Permission Denied" Errors:

**Problem:** Users can't read/write data

**Solutions:**
1. Check if user is authenticated
2. Verify field names match exactly
3. Check data type validations
4. Review size limits

#### "Invalid Argument" Errors:

**Problem:** Rule syntax error

**Solutions:**
1. Check for missing semicolons
2. Verify function names
3. Check parentheses matching
4. Review Firebase docs for syntax

#### Storage Upload Fails:

**Problem:** Can't upload images

**Solutions:**
1. Check file size (max 5MB)
2. Verify file format (JPEG, PNG, WebP)
3. Check user authentication
4. Verify path structure

---

## 📈 Monitoring & Analytics

### Firebase Console Monitoring:

1. **Firestore Usage:**
   - Go to Firestore → Usage
   - Monitor reads/writes
   - Check denied operations

2. **Storage Usage:**
   - Go to Storage → Usage
   - Monitor bandwidth
   - Check storage size

3. **Error Logs:**
   - Go to Firestore → Logs
   - Filter by error type
   - Investigate patterns

### Set Up Alerts:

1. **Budget Alerts:**
   - Set spending limits
   - Configure email notifications
   - Monitor daily usage

2. **Security Alerts:**
   - Enable security monitoring
   - Set up anomaly detection
   - Review suspicious activity

---

## 🎯 Best Practices

### Rule Writing:

1. **Always Authenticate:**
   ```javascript
   allow read: if isAuthenticated();
   ```

2. **Validate Data Types:**
   ```javascript
   && request.resource.data.count is int
   && request.resource.data.tags is list
   ```

3. **Enforce Size Limits:**
   ```javascript
   && request.resource.data.content.size() <= 500
   ```

4. **Use Helper Functions:**
   ```javascript
   function isOwner(userId) {
     return request.auth.uid == userId;
   }
   ```

5. **Deny by Default:**
   ```javascript
   match /{document=**} {
     allow read, write: if false;
   }
   ```

### Storage Best Practices:

1. **Validate File Types:**
   ```javascript
   && request.resource.contentType.matches('image/.*')
   ```

2. **Enforce Size Limits:**
   ```javascript
   && request.resource.size < 5 * 1024 * 1024
   ```

3. **Organize by User:**
   ```javascript
   match /users/{userId}/profile/{fileName}
   ```

---

## 📚 Additional Resources

### Firebase Documentation:
- [Firestore Security Rules](https://firebase.google.com/docs/firestore/security/get-started)
- [Storage Security Rules](https://firebase.google.com/docs/storage/security)
- [Firebase CLI Reference](https://firebase.google.com/docs/cli)

### Testing:
- [Rules Unit Testing](https://firebase.google.com/docs/rules/unit-tests)
- [Firebase Emulator Suite](https://firebase.google.com/docs/emulator-suite)

### Security:
- [Security Rules Best Practices](https://firebase.google.com/docs/rules/best-practices)
- [Common Security Pitfalls](https://firebase.google.com/docs/rules/security)

---

## ✅ Deployment Checklist

### Pre-Deployment:
- [ ] Backup current rules
- [ ] Review all changes
- [ ] Test with emulator
- [ ] Verify field names match app code
- [ ] Check size limits
- [ ] Review security validations

### Deployment:
- [ ] Deploy Firestore rules
- [ ] Deploy Storage rules
- [ ] Verify deployment success
- [ ] Check Firebase Console

### Post-Deployment:
- [ ] Test user operations
- [ ] Test post operations
- [ ] Test message operations
- [ ] Test file uploads
- [ ] Monitor error logs
- [ ] Check performance metrics

### Ongoing:
- [ ] Monitor daily usage
- [ ] Review security logs
- [ ] Update rules as needed
- [ ] Document changes

---

## 🎉 Summary

Your Firebase rules are now updated to support:
- ✅ Complete user profiles with plants & interests
- ✅ End-to-end encrypted messaging
- ✅ Follow/unfollow system
- ✅ Post creation with author metadata
- ✅ Secure file uploads
- ✅ Comprehensive access controls

**Deploy with confidence!** 🚀

---

**Need Help?**
- Check Firebase Console logs
- Review error messages
- Test with emulator first
- Consult Firebase documentation

**Happy Deploying!** 🔥
