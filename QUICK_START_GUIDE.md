# 🚀 Quick Start Guide - PlantSpace

## Get Started in 5 Minutes!

---

## 📋 Prerequisites

Before running the app, ensure you have:

✅ Android Studio (latest version)  
✅ Firebase project configured  
✅ `google-services.json` in `app/` directory  
✅ Internet connection for Firebase

---

## 🔧 Step 1: Sync Gradle

```bash
1. Open project in Android Studio
2. Click "Sync Project with Gradle Files"
3. Wait for dependencies to download
   - Google Tink (encryption)
   - Firebase SDK
   - Compose libraries
4. ✅ Sync should complete without errors
```

---

## 🏗️ Step 2: Build the App

```bash
1. Select your device/emulator
2. Click Run ▶️ (or Shift+F10)
3. Wait for build to complete
4. ✅ App should install and launch
```

---

## 🧪 Step 3: Test Text Posts

### Create Your First Post:

1. **Launch the app** → Welcome screen appears
2. **Sign up/Login** → Navigate to home
3. **Tap the green FAB** (floating action button at bottom)
4. **Type a message:**
   ```
   Testing PlantSpace! 🌱 #PlantCare #Firebase #E2EE
   ```
5. **Tap "Plant Your Sprout"**
6. **✅ Success!** Post appears in feed

### Verify Firebase Storage:

1. Open Firebase Console
2. Navigate to Firestore Database
3. Check `posts/` collection
4. ✅ Your post should be there!

### Test Like Feature:

1. Tap the **water drop icon** 💧 on any post
2. ✅ Icon animates and changes color
3. ✅ Like count increases
4. Check Firebase → Like saved in subcollection

---

## 💬 Step 4: Test E2EE Messaging

### Send an Encrypted Message:

1. **Tap Messages icon** (top right)
2. **Tap any conversation** (or create one)
3. **Type a message:**
   ```
   Hello! This message is encrypted! 🔒
   ```
4. **Tap Send ➤**
5. **✅ Message appears in chat**

### Verify Encryption:

1. **Open Firebase Console**
2. **Navigate to:** Firestore → `messages` collection
3. **Click any message document**
4. **Check the `content` field:**
   - ❌ You should see encrypted gibberish (Base64 encoded)
   - ❌ NOT plain text!
5. **Back in the app:**
   - ✅ Message displays as plain text
   - ✅ Only you and recipient can read it

**Example of encrypted content in Firebase:**
```
"content": "AQIDBAUGBwgJCgsMDQ4PEBESExQVFhcYGRobHB0eHyAh..."
```

**Same message in app:**
```
"Hello! This message is encrypted! 🔒"
```

---

## 🔥 Step 5: Test Real-time Updates

### Setup:
1. Install app on **two devices** (or emulator + physical)
2. Login on both devices

### Test Posts:
1. **Device 1:** Create a new post
2. **Device 2:** Watch home feed
3. ✅ Post appears immediately!

### Test Chat:
1. **Device 1:** Send a message
2. **Device 2:** Watch chat screen
3. ✅ Encrypted message appears instantly!
4. ✅ Auto-decrypted on both sides!

---

## 🎯 Feature Checklist

Run through this checklist:

### Posts:
- [ ] Create post with text
- [ ] Create post with hashtags
- [ ] View feed (posts load)
- [ ] Like a post (animation works)
- [ ] Unlike a post
- [ ] View post detail
- [ ] Add comment (UI works)

### Chat:
- [ ] View conversations list
- [ ] Open a chat
- [ ] Send text message
- [ ] Message appears encrypted in Firebase
- [ ] Message displays decrypted in app
- [ ] Send multiple messages
- [ ] Scroll chat history
- [ ] Check unread counts

### Navigation:
- [ ] All top bar icons work
- [ ] All bottom bar icons work
- [ ] FAB opens create post
- [ ] Back navigation works
- [ ] Screen transitions smooth

---

## ⚠️ Troubleshooting

### App crashes on launch:
```
Problem: Missing google-services.json
Solution: Add Firebase config file to app/ directory
```

### Posts don't save:
```
Problem: Firebase rules too restrictive
Solution: Check Firestore rules allow write access
```

### Messages not encrypting:
```
Problem: Tink not initialized
Solution: Check PlantSpaceApplication is registered in manifest
```

### Encryption errors:
```
Problem: Key generation failed
Solution: Clear app data and restart
```

### Real-time not working:
```
Problem: No internet connection
Solution: Check device network connectivity
```

---

## 🔐 Verify E2EE is Working

### Quick Test:

1. Send message: `"Secret message 🔒"`
2. Open Firebase Console
3. Look at messages collection
4. Find your message document
5. Check `content` field

**✅ Working if:** Content is long encrypted string  
**❌ NOT working if:** Content is plain "Secret message 🔒"

### Security Check:

```
Firebase Shows: "AQIDBAUGBwgJCgsMDQ4P..." ✅ ENCRYPTED
App Shows: "Secret message 🔒"        ✅ DECRYPTED

This means:
- Firebase cannot read your messages ✅
- Only sender and receiver can decrypt ✅
- End-to-end encryption is working ✅
```

---

## 📊 Expected Behavior

### First Time Opening App:
1. Welcome screen with plant animation
2. Login/Signup screens
3. Home feed (empty or sample posts)

### Creating First Post:
1. Tap FAB
2. Type content
3. See hashtag detection
4. Post button enabled
5. Post saves and appears in feed

### First Message:
1. Navigate to Messages
2. Tap conversation
3. Encryption initialized (silent)
4. Send message
5. Message encrypts and saves
6. Message appears decrypted

---

## 🎉 Success Indicators

You'll know everything is working when:

✅ Posts appear in feed  
✅ Posts save to Firebase  
✅ Likes work and persist  
✅ Messages send successfully  
✅ Messages are encrypted in Firebase  
✅ Messages decrypt in app  
✅ Real-time updates work  
✅ No crashes  
✅ Smooth animations  

---

## 📱 Demo Flow

**Perfect 2-minute demo:**

1. **Launch app** (0:00)
2. **Create a post** with hashtags (0:30)
3. **Like another post** (0:45)
4. **Navigate to Messages** (1:00)
5. **Send encrypted message** (1:15)
6. **Show Firebase Console** (1:30)
   - Point out encrypted message
7. **Show decrypted in app** (1:45)
8. **Done!** (2:00)

---

## 🆘 Need Help?

### Check These First:
1. ✅ Gradle sync completed
2. ✅ Firebase configured
3. ✅ Internet connected
4. ✅ App has permissions

### Common Issues:
- **No posts showing:** Create one yourself first
- **Can't login:** Check Firebase Auth is enabled
- **Chat not working:** Verify internet connection
- **Encryption error:** Clear app data and restart

---

## 🎓 Understanding the Features

### Posts are:
- Stored in Firebase Firestore
- Updated in real-time
- Visible to all users
- Persistent across sessions

### Messages are:
- End-to-end encrypted with AES-256-GCM
- Stored encrypted in Firebase
- Only readable by sender and receiver
- Decrypted automatically in app
- Keys stored securely on device

---

## ✨ You're Ready!

The app is now fully functional with:
- ✅ Text-based posts with Firebase
- ✅ 1:1 messaging with E2EE
- ✅ Real-time updates
- ✅ Production-ready code

**Start testing and enjoy! 🌱**

---

*For detailed technical information, see IMPLEMENTATION_COMPLETE.md*
