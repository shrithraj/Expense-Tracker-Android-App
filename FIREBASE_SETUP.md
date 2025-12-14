# Firebase Backend Setup Guide

This guide will help you set up Firebase for your Expense Tracker app to enable cloud sync and authentication.

## Step 1: Create a Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or select an existing project
3. Follow the setup wizard:
   - Enter project name (e.g., "ExpenseTracker")
   - Enable/disable Google Analytics (optional)
   - Click "Create project"

## Step 2: Add Android App to Firebase

1. In Firebase Console, click the Android icon (or "Add app")
2. Enter your app details:
   - **Android package name**: `com.example.expensetracker`
   - **App nickname**: Expense Tracker (optional)
   - **Debug signing certificate SHA-1**: (Optional, for now you can skip)
3. Click "Register app"

## Step 3: Download google-services.json

1. Download the `google-services.json` file
2. Place it in: `app/` directory (same level as `build.gradle.kts`)
   ```
   app/
   ├── google-services.json  ← Place here
   ├── build.gradle.kts
   └── src/
   ```

## Step 4: Enable Firebase Services

### Enable Authentication

1. In Firebase Console, go to **Authentication**
2. Click "Get started"
3. Enable **Email/Password** sign-in method:
   - Click on "Email/Password"
   - Toggle "Enable" to ON
   - Click "Save"

### Enable Firestore Database

1. In Firebase Console, go to **Firestore Database**
2. Click "Create database"
3. Choose **Start in test mode** (for development)
4. Select a location (choose closest to your users)
5. Click "Enable"

**Important**: For production, update Firestore security rules:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/expenses/{expenseId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

## Step 5: Build and Run

1. Sync your project in Android Studio (File → Sync Project with Gradle Files)
2. Build the project (Build → Make Project)
3. Run the app on an emulator or device

## Step 6: Test Authentication

1. When you first open the app, you can:
   - **Sign Up**: Create a new account with email/password
   - **Sign In**: Login with existing credentials
   - **Skip**: Continue without account (data stored locally only)

2. After signing in, your expenses will automatically sync to Firebase!

## Features Enabled

✅ **Cloud Sync**: Your expenses sync across all your devices  
✅ **Authentication**: Secure user accounts with email/password  
✅ **Offline Support**: Works offline, syncs when online  
✅ **Real-time Updates**: Changes sync in real-time  

## Troubleshooting

### Build Errors

- **"google-services.json not found"**: Make sure the file is in `app/` directory
- **"Plugin with id 'com.google.gms.google-services' not found"**: Sync Gradle files

### Authentication Issues

- Check that Email/Password is enabled in Firebase Console
- Verify your package name matches Firebase project

### Sync Issues

- Check internet connection
- Verify user is logged in (check if sync button appears)
- Check Firebase Console → Firestore for data

## Security Notes

⚠️ **For Production**:
1. Update Firestore security rules (see Step 4)
2. Enable App Check for additional security
3. Consider enabling additional authentication methods (Google Sign-In, etc.)

## Need Help?

- [Firebase Documentation](https://firebase.google.com/docs)
- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
- [Firestore Security Rules](https://firebase.google.com/docs/firestore/security/get-started)

