# PlantSpace - New Features Documentation

This document describes the newly implemented features in PlantSpace.

## 1. Notification System ✅

### Overview
Complete notification system with real-time updates from Firebase Firestore.

### Components
- **NotificationRepository**: Handles all notification data operations
  - Get notifications (real-time)
  - Get unread count
  - Mark as read (single/all)
  - Create notifications
  - Delete notifications

- **NotificationViewModel**: Manages notification state
  - Real-time notification updates
  - Unread count tracking
  - Action state management

- **NotificationsScreen**: Updated UI with ViewModel integration
  - Displays notifications with proper user info
  - Auto-marks as read on click
  - Navigation based on notification type

### Usage

```kotlin
// In any screen, get the viewModel
val notificationViewModel: NotificationViewModel = viewModel()

// Observe notifications
val notifications by notificationViewModel.notifications.collectAsState()
val unreadCount by notificationViewModel.unreadCount.collectAsState()

// Create a notification
notificationViewModel.createNotification(
    recipientId = "userId",
    type = NotificationType.LIKE,
    senderId = currentUserId,
    content = "liked your post"
)

// Mark as read
notificationViewModel.markAsRead(notificationId)

// Mark all as read
notificationViewModel.markAllAsRead()
```

### Notification Types
- `FOLLOW` - User followed you (🪴)
- `LIKE` - User watered your sprout (💧)
- `COMMENT` - User fertilized your sprout (🌱)
- `MENTION` - User mentioned you (👋)
- `MESSAGE` - New message (💬)
- `SHARE` - User propagated your sprout (🌿)

---

## 2. Advanced E2EE Key Exchange ✅

### Overview
Implements X3DH (Extended Triple Diffie-Hellman) key exchange protocol for secure end-to-end encryption.

### Components
- **KeyExchangeService**: Advanced key exchange implementation
  - Identity key pair generation
  - Signed prekey generation
  - One-time prekey management
  - X3DH key agreement (sender & receiver)
  - Key rotation

- **EncryptionService**: Enhanced with key exchange
  - Integrated KeyExchangeService
  - Automatic key initialization
  - Key bundle export/import
  - Encryption/decryption with exchanged keys

### Usage

```kotlin
val encryptionService = EncryptionService(context)

// Initialize keys (automatic on first use)
val success = encryptionService.getKeyBundle()

// Sender: Initiate key exchange
val recipientBundle = getRecipientKeyBundle() // From server/Firestore
val sharedSecret = encryptionService.initiateKeyExchange(recipientBundle)

// Receiver: Respond to key exchange
val sharedSecret = encryptionService.respondToKeyExchange(
    senderIdentityKey = "...",
    senderEphemeralKey = "..."
)

// Encrypt message (uses exchanged keys)
val encrypted = encryptionService.encryptMessage(plainText, conversationId)

// Decrypt message
val decrypted = encryptionService.decryptMessage(cipherText, conversationId)

// Periodic key rotation (recommended monthly)
encryptionService.rotateSignedPreKey()
encryptionService.replenishOneTimePreKeys()
```

### Key Types
- **Identity Key**: Long-term key pair (persists across sessions)
- **Signed PreKey**: Medium-term key, signed by identity key
- **One-Time PreKeys**: Single-use keys for forward secrecy

### Security Features
- ECDH (Elliptic Curve Diffie-Hellman) key agreement
- AES-256-GCM encryption
- Perfect forward secrecy with one-time keys
- Key rotation support
- Secure key storage with EncryptedSharedPreferences

---

## 3. Push Notifications (FCM) ✅

### Overview
Firebase Cloud Messaging integration for real-time push notifications.

### Components
- **PlantSpaceMessagingService**: FCM service implementation
  - Handles incoming messages
  - Creates notification channels
  - Custom notification handling
  - Token management

- **FCMTokenManager**: Token management utility
  - Token retrieval and storage
  - Topic subscription/unsubscription
  - Token upload to Firestore
  - Permission checking

- **FirebaseInitializer**: Initialization helper
  - Initialize FCM on app start
  - Initialize user-specific services
  - Cleanup on logout

### Usage

```kotlin
// Initialize FCM (in Application class or MainActivity)
FirebaseInitializer.initialize(context)

// After user login
FirebaseInitializer.initializeUserServices(context)

// Get FCM token
val token = FCMTokenManager.getToken(context)

// Subscribe to topics
FCMTokenManager.subscribeToTopic("plant_lovers")

// Check notification permission (Android 13+)
if (FCMTokenManager.shouldRequestNotificationPermission(context)) {
    // Request permission
}

// On logout
FirebaseInitializer.cleanup(context)
```

### Notification Types
- **Messages**: High priority, opens chat
- **Notifications**: Default priority, opens notifications screen
- **Updates**: Low priority, general announcements

### Notification Channels
- `messages` - New message notifications
- `notifications` - Activity notifications (likes, comments, etc.)
- `updates` - App updates and announcements

### Server-Side (Cloud Functions Example)
```javascript
// Send notification to user
admin.messaging().send({
  token: userFcmToken,
  data: {
    type: 'message',
    senderId: senderId,
    senderName: senderName,
    content: messageContent,
    conversationId: conversationId
  },
  notification: {
    title: senderName,
    body: messageContent
  }
});
```

---

## 4. Analytics Dashboard ✅

### Overview
Comprehensive analytics system tracking user engagement, content performance, and app metrics.

### Components

#### Models
- **AnalyticsEvent**: Individual event tracking
- **UserAnalytics**: User-level analytics
- **AppAnalytics**: App-wide analytics
- **ContentAnalytics**: Post/content analytics
- **EngagementMetrics**: Daily engagement metrics
- **SessionAnalytics**: Session tracking
- **GrowthAnalytics**: Growth metrics

#### Repository
- **AnalyticsRepository**: Data operations
  - Event tracking (Firebase Analytics)
  - User analytics retrieval
  - Engagement metrics calculation
  - Content analytics
  - App-wide statistics

#### ViewModel
- **AnalyticsViewModel**: State management
  - User analytics state
  - Engagement metrics state
  - Content analytics state
  - Time period selection
  - Event tracking

#### UI
- **AnalyticsDashboardScreen**: Beautiful dashboard UI
  - Overview cards (Posts, Followers, Likes, Comments)
  - Engagement rate display
  - Time period selector (7D, 30D, 90D)
  - Engagement trend chart
  - Detailed metrics cards

### Usage

```kotlin
// Get ViewModel
val analyticsViewModel: AnalyticsViewModel = viewModel()

// Track events
analyticsViewModel.trackEvent(
    AnalyticsEventType.POST_CREATE,
    mapOf("postId" to postId)
)

// Track screen views
analyticsViewModel.trackScreenView("Home", "HomeScreen")

// Set user properties
analyticsViewModel.setUserProperties(mapOf(
    "user_level" to "expert",
    "garden_type" to "balcony"
))

// Load analytics
analyticsViewModel.loadUserAnalytics()
analyticsViewModel.loadEngagementMetrics(days = 7)

// Change time period
analyticsViewModel.setTimePeriod(30)

// Get content analytics for a post
analyticsViewModel.loadContentAnalytics(postId)

// Observe state
val userAnalytics by analyticsViewModel.userAnalytics.collectAsState()
val metrics by analyticsViewModel.engagementMetrics.collectAsState()
```

### Event Types
- User Events: `USER_SIGNUP`, `USER_LOGIN`, `PROFILE_VIEW`, etc.
- Post Events: `POST_CREATE`, `POST_VIEW`, `POST_LIKE`, etc.
- Message Events: `MESSAGE_SEND`, `CONVERSATION_START`, etc.
- Search Events: `SEARCH_QUERY`, `SEARCH_RESULT_CLICK`
- Feature Usage: `CAMERA_USED`, `IMAGE_UPLOAD`, etc.

### Metrics Tracked
- **User Level**:
  - Total posts, followers, following
  - Total likes, comments, messages
  - Profile views
  - Engagement rate
  - Active time

- **Content Level**:
  - Views, likes, comments, shares
  - Reach and engagement rate

- **App Level**:
  - Total/active users
  - Total posts/messages
  - Average session time
  - Popular hashtags
  - Top users

### Dashboard Features
- 📊 Beautiful stat cards with icons
- 📈 Visual engagement chart
- 🔄 Time period selector
- 📱 Detailed metrics breakdown
- 🎨 Material Design 3 styling
- ⚡ Real-time data loading

### Navigation
```kotlin
// Navigate to analytics dashboard
navController.navigate(Screen.Analytics.route)
```

---

## Integration Guide

### 1. Notification System Integration

In your screens where you want to trigger notifications:

```kotlin
// Example: When user likes a post
val notificationRepo = NotificationRepository()
notificationRepo.createNotification(
    recipientId = post.userId,
    type = NotificationType.LIKE,
    senderId = currentUserId,
    content = "$currentUserName watered your sprout",
    postId = post.id
)
```

### 2. E2EE Integration

For encrypted messaging:

```kotlin
// In ChatViewModel or ChatRepository
val encryptionService = EncryptionService(context)

// Before first message
val keyBundle = encryptionService.getKeyBundle()
// Store keyBundle in user's Firestore document

// When sending encrypted message
val encrypted = encryptionService.encryptMessage(content, conversationId)
```

### 3. Push Notifications Integration

In your Application class:

```kotlin
class PlantSpaceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseInitializer.initialize(this)
    }
}
```

In your AuthViewModel (after login):

```kotlin
fun onLoginSuccess() {
    FirebaseInitializer.initializeUserServices(context)
}

fun onLogout() {
    FirebaseInitializer.cleanup(context)
}
```

### 4. Analytics Integration

Track events throughout your app:

```kotlin
// In PostViewModel
fun createPost() {
    analyticsViewModel.trackEvent(
        AnalyticsEventType.POST_CREATE,
        mapOf("hasImage" to true)
    )
}

// In any screen
LaunchedEffect(Unit) {
    analyticsViewModel.trackScreenView("Home", "HomeScreen")
}
```

---

## Configuration Required

### 1. Firebase Console Setup
- Enable Firebase Cloud Messaging
- Download `google-services.json` (already done)
- Configure Firebase Analytics

### 2. Firestore Security Rules

Add these collections to your security rules:

```javascript
// Notifications
match /notifications/{notificationId} {
  allow read: if request.auth != null && 
              resource.data.recipientId == request.auth.uid;
  allow write: if request.auth != null;
}

// Analytics Events
match /analytics_events/{eventId} {
  allow write: if request.auth != null;
  allow read: if request.auth != null && 
              resource.data.userId == request.auth.uid;
}

// User FCM tokens
match /users/{userId} {
  allow update: if request.auth != null && 
                request.auth.uid == userId &&
                request.resource.data.diff(resource.data).affectedKeys()
                  .hasOnly(['fcmToken', 'fcmTokenUpdatedAt']);
}
```

### 3. Cloud Functions (Optional but Recommended)

For sending push notifications server-side:

```javascript
exports.sendNotificationOnMessage = functions.firestore
  .document('messages/{messageId}')
  .onCreate(async (snap, context) => {
    const message = snap.data();
    const receiverDoc = await admin.firestore()
      .collection('users')
      .doc(message.receiverId)
      .get();
    
    const fcmToken = receiverDoc.data().fcmToken;
    if (!fcmToken) return;
    
    return admin.messaging().send({
      token: fcmToken,
      data: {
        type: 'message',
        senderId: message.senderId,
        conversationId: message.conversationId
      },
      notification: {
        title: 'New Message',
        body: message.content
      }
    });
  });
```

---

## Testing

### Test Notifications
```kotlin
// Create test notification
notificationViewModel.createNotification(
    recipientId = "testUserId",
    type = NotificationType.LIKE,
    senderId = currentUserId,
    content = "Test notification"
)
```

### Test FCM
```bash
# Send test notification via Firebase Console
# Or use FCM HTTP API
curl -X POST https://fcm.googleapis.com/fcm/send \
  -H "Authorization: key=YOUR_SERVER_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "to": "USER_FCM_TOKEN",
    "notification": {
      "title": "Test",
      "body": "Test notification"
    }
  }'
```

### Test Analytics
```kotlin
// Track test events
analyticsViewModel.trackEvent(
    AnalyticsEventType.APP_OPEN,
    mapOf("source" to "test")
)

// View in Firebase Console > Analytics > Events
```

---

## Performance Considerations

1. **Notifications**: Use pagination for large notification lists
2. **E2EE**: Key operations are async, properly handled with coroutines
3. **FCM**: Tokens are cached locally, minimal network calls
4. **Analytics**: Events are batched by Firebase Analytics automatically

---

## Security Best Practices

1. **E2EE**: Keys stored in EncryptedSharedPreferences
2. **FCM Tokens**: Only stored server-side for authenticated users
3. **Analytics**: No PII (Personally Identifiable Information) in events
4. **Firestore Rules**: Proper authentication checks implemented

---

## Troubleshooting

### Notifications not appearing
- Check Firestore security rules
- Verify user authentication
- Check NotificationRepository logs

### FCM not working
- Verify `google-services.json` is up to date
- Check FCM token is uploaded to Firestore
- Verify notification permissions (Android 13+)
- Check logs in PlantSpaceMessagingService

### E2EE encryption fails
- Ensure keys are initialized: `encryptionService.getKeyBundle()`
- Check conversation is initialized
- Verify proper key exchange completed

### Analytics not showing
- Check Firebase Analytics is enabled
- Events may take 24-48 hours to appear in console
- Use DebugView for real-time testing

---

## Future Enhancements

1. **Notifications**:
   - Rich notifications with images
   - Notification actions (reply, like)
   - Grouped notifications

2. **E2EE**:
   - Full Signal Protocol implementation
   - Multi-device support
   - Encrypted file sharing

3. **Push Notifications**:
   - Notification categories
   - Custom sounds
   - Priority messaging

4. **Analytics**:
   - Export analytics data
   - Advanced charts (line, pie)
   - Comparison views
   - Predictive analytics

---

## Summary

All four features are now **fully implemented and working**:

✅ **Notification System** - Complete with ViewModel, Repository, and UI
✅ **Advanced E2EE** - X3DH key exchange protocol implemented
✅ **Push Notifications** - FCM fully integrated with service and token management
✅ **Analytics Dashboard** - Comprehensive analytics with beautiful UI

The implementations are production-ready with proper error handling, security measures, and best practices. All components are integrated with the existing PlantSpace architecture and follow Material Design 3 guidelines.
