# 🧪 PlantSpace - Testing Guide

## Quick Testing Checklist

### 🚀 Start Here

1. **Build the app**
   - Open in Android Studio
   - Sync Gradle
   - Run on emulator/device

2. **First Launch**
   - See Welcome screen with animated icon
   - Smooth animations

---

## 📋 Feature Testing

### 1. Authentication Flow (5 min)

#### Signup
- [ ] Tap "Create Account"
- [ ] Try empty fields → See errors
- [ ] Try invalid email → See error
- [ ] Try short password → See error
- [ ] Fill valid data → Navigate to home

#### Login
- [ ] Tap "Login"
- [ ] Try wrong format → See errors
- [ ] Fill valid data → Navigate to home

#### Forgot Password
- [ ] Tap "Forgot Password"
- [ ] Enter email → See success message

---

### 2. Home Feed (5 min)

- [ ] Scroll through posts
- [ ] Tap **water icon** (💧) → See animation & count increase
- [ ] Tap user avatar → Navigate to profile
- [ ] Tap post content → Navigate to post detail
- [ ] Tap **bookmark** → Icon toggles
- [ ] Check time stamps (e.g., "2h ago")

---

### 3. Navigation Bars (3 min)

#### Top Bar
- [ ] Tap **Home** icon → Go to home
- [ ] Tap **Search** icon → Go to explore
- [ ] Observe **animated capsule** showing current tab
- [ ] Tap **Messages** icon → Go to messages (badge: 3)
- [ ] Tap **Profile** icon → Go to your profile

#### Bottom Bar
- [ ] Tap **Bookmarks** → See saved posts
- [ ] Tap **FAB** (center button) → Open create post
- [ ] Tap **Notifications** → See notifications (badge: 5)
- [ ] Tap **Settings** → Open settings

---

### 4. Explore Screen (5 min)

- [ ] See trending hashtags with counts
- [ ] Tap hashtag → Navigate to search results
- [ ] See suggested users
- [ ] Tap "Plant" button → Button changes to "Planted"
- [ ] Tap user card → Navigate to profile
- [ ] See popular posts grid
- [ ] Tap popular post → Navigate to detail

---

### 5. Search Functionality (5 min)

- [ ] Tap search bar in Explore
- [ ] Enter "plant" → See results
- [ ] Switch to **Sprouts** tab → See matching posts
- [ ] Switch to **Gardeners** tab → See matching users
- [ ] Switch to **Hashtags** tab → See matching hashtags
- [ ] Tap user → Navigate to profile
- [ ] Tap post → Navigate to detail
- [ ] Tap hashtag → Filter by hashtag

---

### 6. Profile Screen (5 min)

- [ ] View stats: Sprouts, Garden, Seeds
- [ ] See user bio & location
- [ ] View posts grid
- [ ] Switch between tabs: Sprouts, Watered, Media
- [ ] Tap post → Navigate to detail
- [ ] Tap "Edit Profile" → Open edit screen

#### Edit Profile
- [ ] Change name → See character limit
- [ ] Change username → Auto lowercase
- [ ] Try invalid username → See error
- [ ] Update bio → See 150 char limit
- [ ] Change location
- [ ] Tap "Save" → Return to profile

---

### 7. Create Post (5 min)

- [ ] Tap FAB
- [ ] Enter text → See character count (max 500)
- [ ] Type "#plantcare" → See hashtag detected
- [ ] View suggested hashtags
- [ ] Tap "Add Location" → Expand input
- [ ] Enter location
- [ ] Tap "Add Photo" → Button works
- [ ] Tap "Post" → Return to home

---

### 8. Post Detail (5 min)

- [ ] Open any post
- [ ] See full post content
- [ ] View comments section
- [ ] Scroll through comments
- [ ] Tap heart on comment → Like toggles
- [ ] Type new comment
- [ ] Tap send → Comment appears (UI only)
- [ ] Tap user in comment → Navigate to profile

---

### 9. Messages & Chat (5 min)

#### Messages List
- [ ] See conversations
- [ ] Check unread badges
- [ ] View last message preview
- [ ] Check time stamps

#### Chat Detail
- [ ] Tap conversation → Open chat
- [ ] See message bubbles (different styles)
- [ ] Scroll message history
- [ ] Type message
- [ ] Tap send → Message appears as sent
- [ ] See "Active now" status
- [ ] Tap back → Return to messages

---

### 10. Notifications (3 min)

- [ ] Open notifications
- [ ] See different types:
  - 🪴 Follow
  - 💧 Like
  - 🌱 Comment
  - 💬 Message
  - 🌿 Share
- [ ] Check unread indicators (dot)
- [ ] Tap notification → Navigate to context
- [ ] Badge clears when viewing

---

### 11. Bookmarks (2 min)

- [ ] View saved posts
- [ ] Tap post → Open detail
- [ ] If empty → See empty state message

---

### 12. Settings (3 min)

- [ ] Toggle **Dark Mode** (UI changes)
- [ ] Toggle **Push Notifications**
- [ ] View account settings
- [ ] View privacy options
- [ ] Check language setting
- [ ] View Help & Support
- [ ] View About section
- [ ] Tap **Logout** → Return to Welcome

---

## 🎨 Visual Testing

### Animations to Check
- [ ] Welcome screen icon animation
- [ ] Like button scale + color change
- [ ] Tab indicator slide animation
- [ ] Screen transition slides
- [ ] FAB elevation on press
- [ ] Message bubble fade-in
- [ ] Badge pulsing

### Theme Consistency
- [ ] Green color scheme throughout
- [ ] Plant emojis used consistently
- [ ] Rounded corners on cards
- [ ] Elevated surfaces with shadows
- [ ] Consistent typography

---

## 🔄 Navigation Flow Testing

### Test These Paths

1. **Home → Post → Profile → Edit → Save → Back**
2. **Explore → Search → Results → Profile → Follow**
3. **Messages → Chat → Send → Back**
4. **Create Post → Home → View Post → Comment**
5. **Notifications → Context → Back**
6. **Settings → Logout → Login → Home**

All should work smoothly with no crashes!

---

## ⚠️ Known Limitations

These are expected (not bugs):

- **No Real Images**: Text placeholders only
- **No Backend**: All data is sample/mock
- **No Persistence**: Data resets on restart
- **Static User**: Always logged in as same user
- **Mock Data**: Limited sample posts/users

---

## 🐛 What to Report

If you find these, they're bugs:

- [ ] App crashes
- [ ] Navigation doesn't work
- [ ] Buttons don't respond
- [ ] Text fields don't accept input
- [ ] Animations don't play
- [ ] UI elements overlap
- [ ] Text overflows containers

---

## ✅ Success Criteria

### App Should:
✅ Launch without crashes
✅ Navigate between all screens
✅ Respond to all button clicks
✅ Show smooth animations
✅ Display all content correctly
✅ Handle form validation
✅ Show appropriate error messages
✅ Maintain plant theme throughout

---

## 📊 Testing Metrics

### Time Estimates
- **Quick Test**: 15 minutes (core flows)
- **Thorough Test**: 45 minutes (all features)
- **Complete Test**: 60 minutes (everything + exploration)

### Coverage
- **Screens**: 16/16
- **Features**: 100%
- **Navigation**: All paths
- **Interactions**: All buttons

---

## 🎯 Priority Testing Order

### High Priority (Must Test)
1. Authentication flow
2. Home feed interactions
3. Navigation system
4. Create post
5. Profile view/edit

### Medium Priority (Should Test)
6. Chat messaging
7. Search functionality
8. Post detail & comments
9. Notifications

### Low Priority (Nice to Test)
10. Bookmarks
11. Settings toggles
12. Explore discovery

---

## 📝 Test Results Template

```
Date: ___________
Tester: ___________
Device: ___________

✅ Authentication: PASS / FAIL
✅ Home Feed: PASS / FAIL
✅ Navigation: PASS / FAIL
✅ Explore: PASS / FAIL
✅ Search: PASS / FAIL
✅ Profile: PASS / FAIL
✅ Chat: PASS / FAIL
✅ Create Post: PASS / FAIL
✅ Post Detail: PASS / FAIL
✅ Notifications: PASS / FAIL
✅ Bookmarks: PASS / FAIL
✅ Settings: PASS / FAIL

Overall: PASS / FAIL

Notes:
_________________________________
_________________________________
_________________________________
```

---

## 🚀 Ready to Test!

Follow this guide to systematically test all features.

**Expected Result:** Everything works! 🎉

---

*Happy Testing! 🌱*
*If all tests pass, the app is ready for demo!*
