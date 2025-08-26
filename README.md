# Notis Live - Cross-Platform Push Notification App

A complete cross-platform push notification system with separate native Android and iOS apps, unified by a Node.js backend using Firebase Cloud Messaging.

## Features

- 📱 Native Android app (Kotlin + Jetpack Compose)
- 🍎 Native iOS app (Swift + SwiftUI)  
- 🔔 Push notifications via Firebase FCM/APNs
- 📋 Topic-based subscription management
- ⏰ Automated demo notifications every 5 minutes for app store review
- 🎯 Manual subscription toggles for 3 topics:
  - `app-store-demo` - Demo notifications for app store review
  - `lostt-in` - Lostt-In notifications
  - `tlyt-lol` - TLYT LOL notifications

## Project Structure

```
notis-live/
├── backend/           # Node.js server with Firebase Admin SDK
├── android-app/       # Native Android app (Kotlin)  
├── ios-app/          # Native iOS app (Swift)
└── README.md         # This file
```

## Prerequisites

- **Firebase Project**: Create a Firebase project at [https://console.firebase.google.com](https://console.firebase.google.com)
- **Node.js 18+**: For the backend server
- **Android Studio**: For Android development
- **Xcode 15+**: For iOS development (macOS required)

## Setup Instructions

### 1. Firebase Configuration

1. Create a new Firebase project
2. Enable Cloud Messaging
3. Generate service account credentials:
   - Go to Project Settings > Service Accounts
   - Click "Generate new private key"
   - Download the JSON file

#### Android Setup
1. Add Android app to Firebase project
2. Download `google-services.json`
3. Place it in `android-app/app/google-services.json`

#### iOS Setup  
1. Add iOS app to Firebase project
2. Download `GoogleService-Info.plist`
3. Place it in `ios-app/NotisLive/GoogleService-Info.plist`
4. Configure APNs:
   - Apple Developer Account required
   - Create APNs key in Apple Developer Console
   - Upload APNs key to Firebase Console

### 2. Backend Setup

```bash
cd backend
npm install
```

Create `.env` file from `.env.example`:
```bash
cp .env.example .env
```

Edit `.env` with your Firebase service account details:
```env
FIREBASE_PROJECT_ID=your-project-id
FIREBASE_PRIVATE_KEY_ID=your-private-key-id
FIREBASE_PRIVATE_KEY="-----BEGIN PRIVATE KEY-----\nYOUR_PRIVATE_KEY\n-----END PRIVATE KEY-----\n"
FIREBASE_CLIENT_EMAIL=your-service-account@your-project.iam.gserviceaccount.com
# ... other Firebase config values
PORT=3000
```

Start the server:
```bash
npm start
```

The server will:
- Start on port 3000 
- Initialize 3 topics in Firestore
- Send demo notifications every 5 minutes to `app-store-demo` topic

### 3. Android App Setup

1. Open `android-app` in Android Studio
2. Ensure `google-services.json` is in the correct location
3. Update server URL in `NotisApiService.kt` if needed:
   ```kotlin
   const val BASE_URL = "http://10.0.2.2:3000/" // Emulator
   // const val BASE_URL = "http://your-server-ip:3000/" // Real device
   ```
4. Build and run the app

### 4. iOS App Setup

1. Open `ios-app/NotisLive.xcodeproj` in Xcode
2. Ensure `GoogleService-Info.plist` is added to the project
3. Update server URL in `NotisAPIService.swift`:
   ```swift
   private let baseURL = "http://localhost:3000" // Simulator
   // private let baseURL = "http://your-server-ip:3000" // Real device
   ```
4. Configure signing & capabilities:
   - Select your development team
   - Enable Push Notifications capability
   - Enable Background App Refresh capability
5. Build and run the app

## API Endpoints

### Backend REST API

- `GET /api/topics` - Get all available topics
- `POST /api/subscribe` - Subscribe device to topics
- `POST /api/unsubscribe` - Unsubscribe device from topics  
- `POST /api/send` - Send notification to topic (manual testing)
- `GET /health` - Health check

### Example Usage

```bash
# Get topics
curl http://localhost:3000/api/topics

# Subscribe to topic
curl -X POST http://localhost:3000/api/subscribe \
  -H "Content-Type: application/json" \
  -d '{"token":"DEVICE_FCM_TOKEN","topics":["app-store-demo"]}'

# Send test notification  
curl -X POST http://localhost:3000/api/send \
  -H "Content-Type: application/json" \
  -d '{"topic":"app-store-demo","title":"Test","body":"Manual test notification"}'
```

## App Store Review Process

The app includes a demo topic (`app-store-demo`) that automatically receives notifications every 5 minutes. This allows app store reviewers to immediately see push notifications working without manual setup.

### For Android (Google Play)
1. Submit the app normally
2. Reviewers will see notifications within 5 minutes of installing
3. The subscription UI allows them to toggle notifications on/off

### For iOS (App Store)
1. Ensure proper APNs setup and certificates
2. Submit with push notification entitlements
3. Reviewers will see notifications within 5 minutes of installing
4. The subscription UI demonstrates manual topic management

## Development Notes

- **Android**: Uses DataStore for local storage, Retrofit for API calls
- **iOS**: Uses UserDefaults for local storage, URLSession for API calls
- **Backend**: Uses Firebase Admin SDK, node-cron for scheduled notifications
- **Testing**: Demo notifications automatically start when backend runs
- **Production**: Replace server URLs and configure proper Firebase environments

## Troubleshooting

### Android Issues
- Ensure `google-services.json` is in `app/` directory
- Check Firebase project configuration
- Verify notification permissions are granted
- Use `adb logcat` to see FCM token logs

### iOS Issues  
- Ensure `GoogleService-Info.plist` is added to Xcode project
- Verify APNs is properly configured in Firebase
- Check push notification capability is enabled
- Use Xcode console to see FCM token logs

### Backend Issues
- Verify Firebase service account JSON is correctly formatted
- Check that port 3000 is available
- Monitor console logs for Firebase connection status
- Test API endpoints with curl/Postman

## License

MIT License