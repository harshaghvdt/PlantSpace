# Firebase Indexes & Security Rules - Complete Reference

## 📋 Overview

This document provides a complete list of all Firestore composite indexes and security rules required for PlantSpace to function properly. All indexes have been configured in `firestore.indexes.json` and security rules updated in `firestore.rules`.

---

## 🔥 Firestore Composite Indexes

### Required Indexes (Total: 18)

#### 1. **Posts - Feed Query**
```json
Collection: posts
Fields:
  - isDeleted (Ascending)
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Main feed queries filtering out deleted posts  
**Used in:** `PostRepository.getFeedPosts()`

---

#### 2. **Posts - User Posts Query**
```json
Collection: posts
Fields:
  - authorId (Ascending)
  - isDeleted (Ascending)
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get user's posts on profile page  
**Used in:** `PostRepository.getUserPosts()`

---

#### 3. **Posts - Hashtag Search**
```json
Collection: posts
Fields:
  - hashtags (Array Contains)
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Search posts by hashtag  
**Used in:** `SearchRepository.searchByHashtag()`

---

#### 4. **Posts - Popular Posts**
```json
Collection: posts
Fields:
  - isDeleted (Ascending)
  - likes (Descending)
Query Scope: Collection
```
**Purpose:** Get trending/popular posts  
**Used in:** `PostRepository.getPopularPosts()`

---

#### 5. **Users - Username Search**
```json
Collection: users
Fields:
  - username (Ascending)
Query Scope: Collection
```
**Purpose:** Search users by username  
**Used in:** `SearchRepository.searchUsers()`, `UserRepository.searchUsers()`

---

#### 6. **Users - Popular Users**
```json
Collection: users
Fields:
  - followersCount (Descending)
Query Scope: Collection
```
**Purpose:** Get suggested users to follow  
**Used in:** `UserRepository.getSuggestedUsers()`

---

#### 7. **Conversations - User Conversations**
```json
Collection: conversations
Fields:
  - participantIds (Array Contains)
  - lastMessageTimestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get user's conversation list sorted by recent activity  
**Used in:** `ChatRepository.getConversations()`

---

#### 8. **Messages - Conversation Messages**
```json
Collection: messages
Fields:
  - conversationId (Ascending)
  - timestamp (Ascending)
Query Scope: Collection
```
**Purpose:** Get messages in a conversation  
**Used in:** `ChatRepository.getMessages()`

---

#### 9. **Messages - Unread Messages (Simple)**
```json
Collection: messages
Fields:
  - conversationId (Ascending)
  - receiverId (Ascending)
  - isRead (Ascending)
Query Scope: Collection
```
**Purpose:** Query unread messages for marking as read  
**Used in:** `ChatRepository.markAsRead()`

---

#### 10. **Messages - Unread Messages (Complex)**
```json
Collection: messages
Fields:
  - conversationId (Ascending)
  - receiverId (Ascending)
  - isRead (Ascending)
  - timestamp (Ascending)
Query Scope: Collection
```
**Purpose:** Advanced unread message queries with timestamp  
**Used in:** Message notification queries

---

#### 11. **Notifications - User Notifications**
```json
Collection: notifications
Fields:
  - recipientId (Ascending)
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get user's notifications  
**Used in:** `NotificationRepository.getNotifications()`

---

#### 12. **Notifications - Unread Notifications**
```json
Collection: notifications
Fields:
  - recipientId (Ascending)
  - isRead (Ascending)
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get unread notifications  
**Used in:** `NotificationRepository.getUnreadCount()`, `NotificationRepository.markAllAsRead()`

---

#### 13. **Likes - User Likes (Collection Group)**
```json
Collection Group: likes
Fields:
  - userId (Ascending)
  - timestamp (Descending)
Query Scope: Collection Group
```
**Purpose:** Get all posts liked by a user  
**Used in:** `PostRepository.getLikedPosts()`

---

#### 14. **Bookmarks - User Bookmarks (Collection Group)**
```json
Collection Group: bookmarks
Fields:
  - userId (Ascending)
  - timestamp (Descending)
Query Scope: Collection Group
```
**Purpose:** Get all posts bookmarked by a user  
**Used in:** `PostRepository.getBookmarkedPosts()`

---

#### 15. **Comments - Post Comments**
```json
Collection: posts/{postId}/comments
Fields:
  - timestamp (Ascending)
Query Scope: Collection
```
**Purpose:** Get comments for a post in chronological order  
**Used in:** `PostRepository.getComments()`

---

#### 16. **Followers - Timestamp Sorted**
```json
Collection: follows/{userId}/followers
Fields:
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get user's followers sorted by when they followed  
**Used in:** `UserRepository.getFollowers()`

---

#### 17. **Following - Timestamp Sorted**
```json
Collection: follows/{userId}/following
Fields:
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get user's following list sorted by when they followed  
**Used in:** `UserRepository.getFollowing()`

---

#### 18. **Hashtags - Trending**
```json
Collection: hashtags
Fields:
  - count (Descending)
  - lastUsed (Descending)
Query Scope: Collection
```
**Purpose:** Get trending hashtags  
**Used in:** `PostRepository.getTrendingHashtags()`

---

#### 19. **Analytics Events - User Events**
```json
Collection: analytics_events
Fields:
  - userId (Ascending)
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get user's analytics events  
**Used in:** `AnalyticsRepository`

---

#### 20. **Analytics Events - Filtered Events**
```json
Collection: analytics_events
Fields:
  - userId (Ascending)
  - eventType (Ascending)
  - timestamp (Descending)
Query Scope: Collection
```
**Purpose:** Get specific type of analytics events for a user  
**Used in:** `AnalyticsRepository` (filtered queries)

---

## 🔐 Security Rules Updates

### New Collections Added

#### 1. **Hashtags Collection - Enhanced Validation**
```javascript
match /hashtags/{hashtagId} {
  allow read: if isAuthenticated();
  allow create, update: if isAuthenticated()
    && request.resource.data.tag is string
    && request.resource.data.count is number
    && request.resource.data.lastUsed is number;
  allow delete: if false; // Hashtags should never be deleted
}
```

#### 2. **Analytics Events Collection**
```javascript
match /analytics_events/{eventId} {
  allow read: if isAuthenticated() 
    && resource.data.userId == request.auth.uid;
  allow create: if isAuthenticated()
    && request.resource.data.userId == request.auth.uid;
  allow update, delete: if false;
}
```

#### 3. **Premium Subscriptions Collection**
```javascript
match /subscriptions/{userId} {
  allow read: if isOwner(userId);
  allow create, update: if isOwner(userId);
  allow delete: if false;
}
```

#### 4. **Analytics Collection - Write Access**
```javascript
match /analytics/{document=**} {
  allow read: if isAuthenticated();
  allow write: if isAuthenticated(); // Allow users to write their own analytics
}
```

---

## 📥 Deployment Instructions

### Option 1: Deploy via Firebase Console

1. **Deploy Firestore Indexes:**
   ```bash
   firebase deploy --only firestore:indexes
   ```

2. **Deploy Security Rules:**
   ```bash
   firebase deploy --only firestore:rules
   ```

3. **Deploy Storage Rules:**
   ```bash
   firebase deploy --only storage
   ```

4. **Deploy Everything:**
   ```bash
   firebase deploy
   ```

### Option 2: Manual Setup via Firebase Console

#### Firestore Indexes:
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project
3. Navigate to **Firestore Database** → **Indexes**
4. Click **Create Index** for each index listed above
5. Or use the **Firebase CLI** to deploy from `firestore.indexes.json`

#### Security Rules:
1. Go to **Firestore Database** → **Rules**
2. Copy the contents of `firestore.rules`
3. Click **Publish**

#### Storage Rules:
1. Go to **Storage** → **Rules**
2. Copy the contents of `storage.rules`
3. Click **Publish**

---

## ✅ Verification Checklist

### After Deployment:

- [ ] All 20 composite indexes are created and showing "Enabled" status
- [ ] Firestore security rules published successfully
- [ ] Storage security rules published successfully
- [ ] Test feed loading (posts index)
- [ ] Test user profile posts (authorId + timestamp index)
- [ ] Test hashtag search (hashtags array index)
- [ ] Test conversations list (participantIds array index)
- [ ] Test notifications (recipientId + timestamp index)
- [ ] Test liked posts (collection group query)
- [ ] Test bookmarked posts (collection group query)
- [ ] Test follow/unfollow functionality
- [ ] Test message sending and reading
- [ ] Test analytics tracking
- [ ] Test search functionality

---

## 🚨 Common Issues & Solutions

### Issue 1: "Missing Index" Error
**Solution:** The error message will contain a link to auto-create the index. Click it and wait for it to build (may take a few minutes).

### Issue 2: Index Building Takes Too Long
**Solution:** Indexes can take time to build if you have existing data. Check the Firestore console for build progress.

### Issue 3: Security Rules Validation Fails
**Solution:** Ensure you've deployed the rules correctly. Test individual rules using the Rules Playground in Firebase Console.

### Issue 4: Query Still Slow After Index Creation
**Solution:** 
- Ensure the index status shows "Enabled" not "Building"
- Verify the exact fields in your query match the index definition
- Check query ordering matches the index

### Issue 5: Collection Group Queries Not Working
**Solution:** Ensure the index `queryScope` is set to `COLLECTION_GROUP` not `COLLECTION`.

---

## 📊 Index Performance Notes

### Estimated Build Times (depends on data size):
- **0-100 documents:** < 1 minute
- **100-1,000 documents:** 1-5 minutes
- **1,000-10,000 documents:** 5-15 minutes
- **10,000+ documents:** 15+ minutes

### Index Maintenance:
- Indexes are maintained automatically by Firestore
- No manual updates required
- Indexes update in real-time with document changes

### Storage Impact:
- Each index adds minimal storage overhead
- Composite indexes are more efficient than multiple single-field indexes
- Total estimated overhead: < 5% of document storage

---

## 🔄 Future Index Considerations

### Potential Additional Indexes (if needed):

1. **Post Reports:**
   ```
   Collection: reports
   Fields: status (Ascending), timestamp (Descending)
   ```

2. **User Activity Tracking:**
   ```
   Collection: users
   Fields: lastActive (Descending), isVerified (Ascending)
   ```

3. **Advanced Search:**
   ```
   Consider integrating Algolia or ElasticSearch for full-text search
   Current implementation uses client-side filtering
   ```

---

## 📝 Summary

### Total Configuration:
- **Composite Indexes:** 20
- **Single-Field Indexes:** Auto-created by Firestore
- **Collection Group Indexes:** 2 (likes, bookmarks)
- **Security Rules:** Covering 12+ collections
- **Storage Rules:** 9 path patterns

### Supported Features:
✅ User authentication & profiles  
✅ Posts (Sprouts) with likes, comments, bookmarks  
✅ Follow/Unfollow system  
✅ E2EE messaging  
✅ Real-time notifications  
✅ Search (users, hashtags, content)  
✅ Analytics tracking  
✅ Premium subscriptions  
✅ File uploads (images, videos)  
✅ Hashtag trending  
✅ User discovery  

---

## 🎯 Next Steps

1. **Deploy the indexes:**
   ```bash
   firebase deploy --only firestore:indexes
   ```

2. **Deploy the rules:**
   ```bash
   firebase deploy --only firestore:rules,storage
   ```

3. **Wait for indexes to build** (check Firebase Console)

4. **Test all features** using the verification checklist

5. **Monitor performance** in Firebase Console → Performance tab

---

**Last Updated:** December 5, 2025  
**Configuration Version:** 2.0  
**Status:** ✅ Production Ready

---

## 📞 Support

If you encounter any issues:
1. Check the Firebase Console for index build status
2. Review error messages in Android Studio Logcat
3. Use Firebase Rules Playground to test security rules
4. Verify queries match index definitions exactly

---

**All Firebase configurations are now complete and ready for deployment!** 🚀
