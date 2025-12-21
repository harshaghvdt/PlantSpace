# 🚀 Firebase Deployment Checklist

## Quick Deployment Commands

### Deploy Everything at Once
```bash
firebase deploy
```

### Deploy Specific Components
```bash
# Indexes only
firebase deploy --only firestore:indexes

# Security rules only
firebase deploy --only firestore:rules

# Storage rules only
firebase deploy --only storage

# Rules + Indexes
firebase deploy --only firestore
```

---

## 📋 Pre-Deployment Checklist

- [ ] Firebase CLI installed (`npm install -g firebase-tools`)
- [ ] Logged into Firebase (`firebase login`)
- [ ] Correct project selected (`firebase use --add`)
- [ ] Review `firestore.rules` for any custom modifications
- [ ] Review `firestore.indexes.json` for completeness
- [ ] Review `storage.rules` for file upload permissions

---

## 🔍 What Was Updated

### Files Modified:
1. **`firestore.rules`**
   - ✅ Added validation for hashtags collection
   - ✅ Added analytics_events collection rules
   - ✅ Added premium subscriptions collection rules
   - ✅ Updated analytics collection to allow user writes

2. **`firestore.indexes.json`**
   - ✅ Added hashtag search index (posts + hashtags array)
   - ✅ Added complex message query index (4 fields)
   - ✅ Added hashtags trending index
   - ✅ Added users by followers count index
   - ✅ Added analytics events indexes (2 variations)
   - **Total: 20 composite indexes configured**

3. **`storage.rules`**
   - ✅ No changes needed (already comprehensive)

---

## 📊 Index Summary

### Critical Indexes (Must Have):
1. Posts feed (isDeleted + timestamp)
2. User posts (authorId + isDeleted + timestamp)
3. Conversations (participantIds + lastMessageTimestamp)
4. Notifications (recipientId + timestamp)
5. Messages (conversationId + timestamp)

### Feature-Specific Indexes:
6. Hashtag search (hashtags array + timestamp)
7. User search (username)
8. Liked posts (userId + timestamp - Collection Group)
9. Bookmarked posts (userId + timestamp - Collection Group)
10. Unread messages (conversationId + receiverId + isRead)

### Enhancement Indexes:
11. Popular posts (isDeleted + likes)
12. Trending hashtags (count + lastUsed)
13. Popular users (followersCount)
14. Analytics events (userId + timestamp)
15. Followers/Following (timestamp)

---

## ✅ Post-Deployment Verification

### 1. Check Index Status
```bash
# View in Firebase Console
https://console.firebase.google.com/project/YOUR_PROJECT/firestore/indexes
```

Wait for all indexes to show **"Enabled"** status (not "Building")

### 2. Test Core Features

**Feed Loading:**
```kotlin
// Should work without errors
postRepository.getFeedPosts(20)
```

**Search:**
```kotlin
// Should return results
searchRepository.searchByHashtag("plants")
searchRepository.searchUsers("john")
```

**Conversations:**
```kotlin
// Should load conversation list
chatRepository.getConversations()
```

**Notifications:**
```kotlin
// Should load notifications
notificationRepository.getNotifications()
```

### 3. Monitor Errors

Check Android Studio Logcat for:
- ❌ "FAILED_PRECONDITION: The query requires an index"
- ❌ "PERMISSION_DENIED" errors
- ✅ No errors = successful deployment

---

## 🔐 Security Rules Testing

### Test in Firebase Console Rules Playground:

**Test 1: User can read own profile**
```javascript
Auth: {uid: "user123"}
Operation: get
Path: /databases/(default)/documents/users/user123
Expected: ✅ Allow
```

**Test 2: User can create post**
```javascript
Auth: {uid: "user123"}
Operation: create
Path: /databases/(default)/documents/posts/post123
Data: {
  authorId: "user123",
  content: "Test post",
  timestamp: 1234567890
}
Expected: ✅ Allow
```

**Test 3: User cannot read other's notifications**
```javascript
Auth: {uid: "user123"}
Operation: get
Path: /databases/(default)/documents/notifications/notif456
Data: {recipientId: "user456"}
Expected: ❌ Deny
```

---

## 🎯 Feature Coverage

### Fully Indexed Features:
✅ User authentication & profiles  
✅ Posts (create, read, update, delete)  
✅ Likes & Bookmarks (with collection group queries)  
✅ Comments on posts  
✅ Follow/Unfollow system  
✅ Real-time messaging (E2EE)  
✅ Conversations list  
✅ Notifications (real-time)  
✅ Search (users, hashtags)  
✅ Trending hashtags  
✅ Popular posts  
✅ Analytics tracking  

### No Index Required:
- Single document reads (by ID)
- Document updates/deletes
- Small collections (< 50 docs)
- Admin operations

---

## 🐛 Troubleshooting

### Issue: "Missing Index" Error

**Error Message:**
```
FAILED_PRECONDITION: The query requires an index. 
You can create it here: https://console.firebase.google.com/...
```

**Solution:**
1. Click the link in the error message
2. Or manually add the index to `firestore.indexes.json`
3. Deploy: `firebase deploy --only firestore:indexes`
4. Wait for index to build (check console)

---

### Issue: "Permission Denied"

**Possible Causes:**
- User not authenticated
- Trying to access someone else's private data
- Security rules not deployed

**Solution:**
1. Check user authentication status
2. Review security rules for the operation
3. Redeploy rules: `firebase deploy --only firestore:rules`
4. Test in Rules Playground

---

### Issue: Slow Queries After Index

**Possible Causes:**
- Index still building
- Wrong index being used
- Query structure doesn't match index

**Solution:**
1. Wait for "Enabled" status in console
2. Verify query fields match index exactly
3. Check field order in query matches index
4. Use `Query.explain()` to debug (if available)

---

## 📈 Performance Expectations

### With Indexes:
- ✅ Feed loads: < 500ms
- ✅ Search results: < 300ms
- ✅ User profiles: < 200ms
- ✅ Conversations list: < 400ms
- ✅ Notifications: < 300ms

### Without Indexes:
- ❌ Queries fail or timeout
- ❌ "Missing index" errors
- ❌ Poor user experience

---

## 🔄 Rollback Plan

If deployment causes issues:

### 1. Revert Rules
```bash
# Edit firestore.rules to previous version
git checkout HEAD~1 firestore.rules

# Deploy old rules
firebase deploy --only firestore:rules
```

### 2. Disable Problematic Index
1. Go to Firebase Console → Firestore → Indexes
2. Find the problematic index
3. Click three dots → Delete
4. Remove from `firestore.indexes.json`

### 3. Full Rollback
```bash
# Revert all Firebase files
git checkout HEAD~1 firestore.rules firestore.indexes.json storage.rules

# Deploy old configuration
firebase deploy
```

---

## 📞 Support Resources

- **Firebase Console:** https://console.firebase.google.com
- **Firebase Documentation:** https://firebase.google.com/docs
- **Firestore Indexes Guide:** https://firebase.google.com/docs/firestore/query-data/indexing
- **Security Rules Guide:** https://firebase.google.com/docs/firestore/security/get-started

---

## ✨ Final Steps

1. **Deploy:**
   ```bash
   firebase deploy
   ```

2. **Wait for indexes to build** (5-15 minutes typically)

3. **Test all features** in the app

4. **Monitor Firebase Console** for errors

5. **Check Logcat** for any permission issues

6. **Verify performance** improvements

---

## 🎉 Success Indicators

✅ All indexes show "Enabled" in Firebase Console  
✅ No "Missing Index" errors in Logcat  
✅ No "Permission Denied" errors  
✅ Feed loads quickly  
✅ Search returns results  
✅ Messaging works smoothly  
✅ Notifications appear in real-time  
✅ Follow/unfollow updates immediately  

---

**When all indicators are green, your Firebase deployment is complete!** 🚀

**Last Updated:** December 5, 2025  
**Status:** Ready for Deployment
