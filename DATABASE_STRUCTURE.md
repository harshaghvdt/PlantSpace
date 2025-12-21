# 📊 PlantSpace Database Structure

## 🔥 Firestore Collections

### 1. Users Collection (`users/{userId}`)

**Purpose:** Store user profiles and account information

**Fields:**
```kotlin
{
  id: String                    // User ID (matches Auth UID)
  username: String              // Unique username (3-20 chars, lowercase, alphanumeric + _)
  fullName: String              // Display name (2-50 chars)
  email: String                 // Email address (validated)
  bio: String                   // User bio (max 150 chars)
  profileImageUrl: String       // Profile picture URL
  coverImageUrl: String         // Cover/banner image URL
  location: String              // City, Country (max 100 chars)
  website: String               // Personal website URL (max 200 chars)
  plantsGrown: List<String>     // List of plant names user grows
  plantsLiked: List<String>     // List of plant names user likes
  interests: List<String>       // Gardening interests/topics
  joinDate: Long                // Account creation timestamp
  followersCount: Int           // Number of followers
  followingCount: Int           // Number of users following
  postsCount: Int               // Number of posts created
  isVerified: Boolean           // Verification badge
  isProfileComplete: Boolean    // Profile setup completed
  createdAt: Long               // Account creation timestamp
  lastActive: Long              // Last activity timestamp
}
```

**Subcollections:**

#### `users/{userId}/followers/{followerId}`
```kotlin
{
  userId: String                // Follower's user ID
  timestamp: Long               // When they followed
}
```

#### `users/{userId}/following/{followingId}`
```kotlin
{
  userId: String                // User being followed
  timestamp: Long               // When started following
}
```

#### `users/{userId}/blocked/{blockedUserId}`
```kotlin
{
  userId: String                // Blocked user ID
  timestamp: Long               // When blocked
}
```

**Security Rules:**
- ✅ Anyone authenticated can read profiles
- ✅ Only owner can create/update their profile
- ✅ Email and createdAt are immutable
- ✅ Username must be unique and valid format
- ✅ Bio max 150 characters
- ✅ Location max 100 characters

---

### 2. Posts Collection (`posts/{postId}`)

**Purpose:** Store user posts (called "Sprouts" in UI)

**Fields:**
```kotlin
{
  id: String                    // Post ID
  authorId: String              // Author's user ID
  authorUsername: String        // Author's username (for search)
  authorName: String            // Author's display name
  authorProfileImage: String    // Author's profile pic URL
  content: String               // Post text content (max 500 chars)
  imageUrls: List<String>       // Post images (max 4)
  hashtags: List<String>        // Hashtags (max 10)
  timestamp: Long               // Creation timestamp
  likes: Int                    // Like count
  comments: Int                 // Comment count
  shares: Int                   // Share count
}
```

**Subcollections:**

#### `posts/{postId}/likes/{userId}`
```kotlin
{
  userId: String                // User who liked
  timestamp: Long               // When liked
}
```

#### `posts/{postId}/comments/{commentId}`
```kotlin
{
  id: String                    // Comment ID
  authorId: String              // Commenter's user ID
  content: String               // Comment text (max 300 chars)
  timestamp: Long               // When commented
  likes: Int                    // Comment likes
}
```

**Security Rules:**
- ✅ Anyone authenticated can read posts
- ✅ Only authenticated users can create posts
- ✅ Content 1-500 characters
- ✅ Max 10 hashtags
- ✅ Max 4 images
- ✅ Only author can update/delete post

---

### 3. Conversations Collection (`conversations/{conversationId}`)

**Purpose:** Store E2EE chat conversation metadata

**Fields:**
```kotlin
{
  id: String                    // Conversation ID
  participants: List<String>    // User IDs (always 2)
  encryptionKey: String         // Encrypted conversation key
  lastMessage: String           // Last message preview (encrypted)
  lastMessageTime: Long         // Last message timestamp
  createdAt: Long               // Conversation creation time
  updatedAt: Long               // Last update time
}
```

**Subcollections:**

#### `conversations/{conversationId}/messages/{messageId}`
```kotlin
{
  id: String                    // Message ID
  senderId: String              // Sender's user ID
  encryptedContent: String      // AES-256-GCM encrypted message
  timestamp: Long               // When sent
  isRead: Boolean               // Read status
  readAt: Long?                 // When read
}
```

**Security Rules:**
- ✅ Only participants can read conversation
- ✅ Participants can create/update
- ✅ Must have exactly 2 participants
- ✅ Must have encryption key
- ✅ Messages encrypted (max 5000 chars encrypted)

---

### 4. Messages Collection (`messages/{messageId}`)

**Purpose:** Store individual E2EE messages (top-level for queries)

**Fields:**
```kotlin
{
  id: String                    // Message ID
  conversationId: String        // Parent conversation ID
  senderId: String              // Sender's user ID
  receiverId: String            // Receiver's user ID
  participants: List<String>    // Both user IDs
  encryptedContent: String      // AES-256-GCM encrypted message
  timestamp: Long               // When sent
  isRead: Boolean               // Read status
  readAt: Long?                 // When read
}
```

**Security Rules:**
- ✅ Only participants can read messages
- ✅ Only sender can create
- ✅ Encrypted content required
- ✅ Max 5000 characters (encrypted)
- ✅ Exactly 2 participants

---

### 5. Notifications Collection (`notifications/{notificationId}`)

**Purpose:** Store user notifications

**Fields:**
```kotlin
{
  id: String                    // Notification ID
  recipientId: String           // User receiving notification
  type: String                  // Type: like, comment, follow, mention
  actorId: String               // User who triggered notification
  actorName: String             // Actor's display name
  actorImage: String            // Actor's profile pic
  postId: String?               // Related post ID (if applicable)
  message: String               // Notification message
  timestamp: Long               // When created
  isRead: Boolean               // Read status
  readAt: Long?                 // When read
}
```

**Security Rules:**
- ✅ Only recipient can read their notifications
- ✅ Any authenticated user can create
- ✅ Only recipient can update (mark as read)
- ✅ Only recipient can delete

---

### 6. Bookmarks Collection (`bookmarks/{userId}`)

**Purpose:** Store user's bookmarked posts

**Fields:**
```kotlin
{
  userId: String                // User ID
  createdAt: Long               // When created
  updatedAt: Long               // Last updated
}
```

**Subcollections:**

#### `bookmarks/{userId}/posts/{postId}`
```kotlin
{
  postId: String                // Bookmarked post ID
  timestamp: Long               // When bookmarked
}
```

**Security Rules:**
- ✅ Only owner can read/write bookmarks
- ✅ Private to user

---

### 7. Hashtags Collection (`hashtags/{hashtagId}`)

**Purpose:** Track trending hashtags and counts

**Fields:**
```kotlin
{
  tag: String                   // Hashtag (without #)
  count: Int                    // Number of posts using this tag
  lastUsed: Long                // Last time used
  trending: Boolean             // Is currently trending
}
```

**Security Rules:**
- ✅ Anyone can read hashtags
- ✅ System updates counts
- ✅ No deletion allowed

---

### 8. User Settings Collection (`userSettings/{userId}`)

**Purpose:** Store user preferences and settings

**Fields:**
```kotlin
{
  userId: String                // User ID
  themeType: String             // PLANT_THEME or MATERIAL_THEME
  darkMode: String              // LIGHT, DARK, or SYSTEM
  notificationsEnabled: Boolean // Push notifications
  emailNotifications: Boolean   // Email notifications
  privateAccount: Boolean       // Account privacy
  language: String              // App language
}
```

**Security Rules:**
- ✅ Only owner can read/write settings
- ✅ Private to user

---

### 9. Reports Collection (`reports/{reportId}`)

**Purpose:** Store content/user reports

**Fields:**
```kotlin
{
  id: String                    // Report ID
  reporterId: String            // User who reported
  reportedId: String            // Reported user/post ID
  type: String                  // USER, POST, COMMENT
  reason: String                // Report reason
  description: String           // Detailed description
  timestamp: Long               // When reported
  status: String                // PENDING, REVIEWED, RESOLVED
}
```

**Security Rules:**
- ✅ Only system/admins can read
- ✅ Any user can create report
- ✅ No updates/deletes

---

## 📦 Firebase Storage Structure

### User Profile Images
```
users/{userId}/profile/{fileName}
```
- Max size: 5MB
- Formats: JPEG, PNG, WebP, HEIC
- Only owner can upload/delete

### User Cover Images
```
users/{userId}/cover/{fileName}
```
- Max size: 5MB
- Formats: JPEG, PNG, WebP
- Only owner can upload/delete

### Post Images
```
posts/{userId}/{postId}/{fileName}
```
- Max size: 5MB per image
- Max 4 images per post
- Formats: JPEG, PNG, WebP, HEIC
- Only post author can upload/delete

### Post Videos (Future)
```
posts/{userId}/{postId}/videos/{fileName}
```
- Max size: 50MB
- Formats: MP4, QuickTime, WebM
- Only post author can upload/delete

### Message Attachments
```
messages/{senderId}/{conversationId}/{fileName}
messages/{senderId}/{conversationId}/images/{fileName}
```
- Max size: 5MB (images), 50MB (videos)
- Only sender can upload
- Only participants can view

### Temporary Uploads
```
temp/{userId}/{fileName}
```
- For image processing before posting
- Max size: 5MB
- Auto-delete after 24 hours (implement with Cloud Functions)

### Plant Care Images
```
plants/{userId}/{plantId}/{fileName}
```
- User's plant photos
- Max size: 5MB
- Only owner can upload/delete

---

## 🔍 Indexing Strategy

### Recommended Firestore Indexes:

#### Posts Collection:
```
Collection: posts
Fields: authorId (Ascending), timestamp (Descending)
Query Scope: Collection
```

```
Collection: posts
Fields: hashtags (Array), timestamp (Descending)
Query Scope: Collection
```

#### Messages Collection:
```
Collection: messages
Fields: conversationId (Ascending), timestamp (Descending)
Query Scope: Collection
```

```
Collection: messages
Fields: participants (Array), timestamp (Descending)
Query Scope: Collection
```

#### Notifications Collection:
```
Collection: notifications
Fields: recipientId (Ascending), timestamp (Descending)
Query Scope: Collection
```

```
Collection: notifications
Fields: recipientId (Ascending), isRead (Ascending), timestamp (Descending)
Query Scope: Collection
```

---

## 📈 Data Size Limits

### Firestore Limits:
- Document size: **1 MB max**
- Field name: **1,500 bytes max**
- String field: **1 MB max**
- Array elements: **20,000 max**
- Nesting depth: **20 levels max**

### Custom Limits (Enforced by Rules):
- Post content: **500 characters**
- Comment content: **300 characters**
- Bio: **150 characters**
- Location: **100 characters**
- Website: **200 characters**
- Username: **3-20 characters**
- Full name: **2-50 characters**
- Hashtags per post: **10 max**
- Images per post: **4 max**
- Encrypted message: **5000 characters**

### Storage Limits:
- Profile/Post images: **5 MB max**
- Videos: **50 MB max**

---

## 🔐 Security Summary

### Authentication Required:
- ✅ All read operations
- ✅ All write operations
- ✅ File uploads/downloads

### Ownership Validation:
- ✅ Users can only modify their own data
- ✅ Post authors can only modify their posts
- ✅ Message senders can only send as themselves
- ✅ File uploads restricted to owners

### Data Validation:
- ✅ Email format validation
- ✅ Username format validation
- ✅ Content length limits
- ✅ Data type validation
- ✅ Required fields enforcement

### Privacy Controls:
- ✅ Messages only visible to participants
- ✅ Bookmarks private to user
- ✅ Settings private to user
- ✅ Blocked users list private

---

## 📊 Query Examples

### Get User's Posts:
```kotlin
firestore.collection("posts")
    .whereEqualTo("authorId", userId)
    .orderBy("timestamp", Query.Direction.DESCENDING)
    .limit(20)
    .get()
```

### Search Posts by Hashtag:
```kotlin
firestore.collection("posts")
    .whereArrayContains("hashtags", hashtag)
    .orderBy("timestamp", Query.Direction.DESCENDING)
    .limit(50)
    .get()
```

### Get User's Followers:
```kotlin
firestore.collection("users")
    .document(userId)
    .collection("followers")
    .orderBy("timestamp", Query.Direction.DESCENDING)
    .get()
```

### Get Conversation Messages:
```kotlin
firestore.collection("conversations")
    .document(conversationId)
    .collection("messages")
    .orderBy("timestamp", Query.Direction.ASCENDING)
    .limit(50)
    .get()
```

### Get User Notifications:
```kotlin
firestore.collection("notifications")
    .whereEqualTo("recipientId", userId)
    .whereEqualTo("isRead", false)
    .orderBy("timestamp", Query.Direction.DESCENDING)
    .limit(20)
    .get()
```

---

## 🎯 Best Practices

### Data Modeling:
1. **Denormalize for reads** - Store author info in posts
2. **Use subcollections** - For one-to-many relationships
3. **Limit array sizes** - Max 10 hashtags, 4 images
4. **Index strategically** - Only for common queries

### Security:
1. **Validate all inputs** - Size, format, type
2. **Enforce ownership** - Users can only modify their data
3. **Use helper functions** - Reusable validation logic
4. **Deny by default** - Explicit allow rules only

### Performance:
1. **Batch writes** - For atomic operations
2. **Limit query results** - Pagination with limits
3. **Cache frequently accessed data** - Client-side caching
4. **Optimize indexes** - Only necessary indexes

---

**Database structure is production-ready!** 🚀
