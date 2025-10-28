# WebRTC Demo Android Application

A production-ready Android video calling application built with Kotlin, Jetpack Compose, and WebRTC for real-time peer-to-peer communication.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2025.10.01-green.svg)](https://developer.android.com/jetpack/compose)
[![WebRTC](https://img.shields.io/badge/WebRTC-137.7151.04-orange.svg)](https://webrtc.org)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-brightgreen.svg)](https://developer.android.com/about/versions/nougat)

---

## 📋 Table of Contents

- [Features](#-features)
- [Technology Stack](#-technology-stack)
- [WebRTC Library Justification](#-webrtc-library-justification)
- [Architecture](#-architecture)
- [Setup Instructions](#-setup-instructions)
- [Project Structure](#-project-structure)
- [Permissions](#-permissions)
- [Signaling Implementation](#-signaling-implementation)
- [Screenshots](#-screenshots)
- [Contributing](#-contributing)
- [License](#-license)

---

## ✨ Features

- 🎥 **Real-time Video Calling**: Peer-to-peer video communication using WebRTC
- 🎤 **Audio Support**: Two-way audio communication
- 📱 **Modern UI**: Built entirely with Jetpack Compose and Material3
- 🔒 **Room-based System**: Join or create rooms with unique IDs
- 👥 **Two-Participant Limit**: Enforced room capacity for optimal performance
- 🖼️ **Picture-in-Picture**: Draggable local video preview
- 🔐 **Permission Handling**: Elegant runtime permission requests
- 🔥 **Firebase Firestore**: Real-time signaling using Firebase
- 🎨 **Material Design 3**: Modern and beautiful UI components
- 🧭 **Navigation**: Jetpack Compose Navigation for seamless screen transitions

---

## 🛠 Technology Stack

### Core Technologies

| Component | Technology | Version |
|-----------|-----------|---------|
| **Language** | Kotlin | 2.2.21 |
| **UI Framework** | Jetpack Compose | BOM 2025.10.01 |
| **WebRTC Library** | io.github.webrtc-sdk:android | 137.7151.04 |
| **Signaling** | Firebase Firestore | 25.1.4 |
| **Min SDK** | Android 7.0 (Nougat) | 24 |
| **Target SDK** | Android 15 | 35 |
| **Build System** | Gradle (Kotlin DSL) | 8.12.3 |

### Key Dependencies

- **androidx.compose.material3**: Material Design 3 components
- **androidx.navigation.compose**: Navigation for Compose
- **com.google.accompanist:accompanist-permissions**: Permission handling
- **com.jakewharton.timber:timber**: Logging
- **com.google.firebase:firebase-firestore-ktx**: Cloud Firestore

---

## 🔍 WebRTC Library Justification

### Why `io.github.webrtc-sdk:android` Instead of `org.webrtc:google-webrtc`?

Based on the [official WebRTC Android documentation](https://webrtc.github.io/webrtc-org/native-code/android/), we chose `io.github.webrtc-sdk:android` for the following technical reasons:

#### 1. **Official Prebuilt Library Limitations**

The `org.webrtc:google-webrtc:1.0.+` library documented at [webrtc.org](https://webrtc.github.io/webrtc-org/native-code/android/) has critical issues:

> **"These libraries are compiled from the tip-of-tree and are meant for development purposes only."**  
> — Official WebRTC Documentation

**Problems:**
- ⚠️ **Not Production-Ready**: Explicitly marked for development only
- ⚠️ **JCenter Deprecated**: JCenter was sunset in May 2021, making artifacts unreliable
- ⚠️ **No Stable Releases**: Only unstable tip-of-tree builds
- ⚠️ **Poor Versioning**: No semantic versioning or release guarantees

#### 2. **Manual Compilation is Impractical**

The official WebRTC documentation requires extensive manual compilation


**Why This Approach is Impractical:**

| Requirement | Impact |
|------------|--------|
| **Platform** | Linux-only (excludes Windows/macOS developers) |
| **Storage** | ~16 GB checkout size (~8 GB for Android SDK/NDK alone) |
| **Build Time** | Hours for initial setup and compilation |
| **Expertise** | Requires deep knowledge of GN, Ninja, native build systems |
| **CI/CD** | Significant pipeline complexity |
| **Team Efficiency** | High barrier to entry for new developers |

#### 3. **Community-Maintained Solution Benefits**

Our chosen library `io.github.webrtc-sdk:android` provides:

✅ **Officially Sourced**: Built directly from the WebRTC.org repository  
✅ **Production-Ready**: Properly versioned with semantic versioning (137.7151.04)  
✅ **Maven Central**: Distributed via stable Maven Central (not deprecated JCenter)  
✅ **Pre-compiled**: No manual compilation required  
✅ **Multi-Architecture**: ARM, ARM64, x86, x86_64 support out of the box  
✅ **Cross-Platform Dev**: Works on Windows, macOS, and Linux  
✅ **Active Maintenance**: Regular updates following official WebRTC releases  
✅ **Industry Standard**: Widely adopted in the Android WebRTC community  

#### 4. **Comparison Table**

| Aspect | org.webrtc:google-webrtc | Manual Compilation | ✅ io.github.webrtc-sdk:android |
|--------|-------------------------|-------------------|------------------------------|
| **Production Ready** | ❌ No (dev only) | ✅ Yes | ✅ Yes |
| **Repository** | ⚠️ JCenter (deprecated) | N/A | ✅ Maven Central |
| **Platform Support** | Any | ❌ Linux only | ✅ Any |
| **Setup Time** | Minutes | Hours/Days | Minutes |
| **Storage Required** | ~100 MB | ~16 GB | ~100 MB |
| **Build Expertise** | None | High | None |
| **Maintenance Effort** | Low | Very High | Low |
| **CI/CD Complexity** | Low | Very High | Low |
| **Version Control** | Poor | Full | Excellent |
| **Same WebRTC Source** | ✅ Yes | ✅ Yes | ✅ Yes |

#### 5. **Conclusion**

The `io.github.webrtc-sdk:android` library is the pragmatic, industry-standard choice that:

- Avoids deprecated repositories and development-only builds
- Eliminates impractical 16GB+ manual compilation requirements
- Provides production-ready, semantically versioned releases
- Uses the **exact same official WebRTC codebase**
- Enables efficient cross-platform development workflows
- Follows best practices adopted throughout the Android WebRTC community

**This approach delivers full WebRTC functionality while maintaining modern development standards.**

#### 📚 References

- [Official WebRTC Android Documentation](https://webrtc.github.io/webrtc-org/native-code/android/)
- [WebRTC Native Code Overview](https://webrtc.github.io/webrtc-org/native-code/)

---

## 🏗 Architecture

### WebRTC Implementation

The application implements a complete WebRTC architecture:

```
┌─────────────────┐         ┌──────────────────┐         ┌─────────────────┐
│   User A        │         │  Firebase        │         │   User B        │
│   (Offerer)     │◄───────►│  Firestore       │◄───────►│   (Answerer)    │
└─────────────────┘         └──────────────────┘         └─────────────────┘
        │                      Signaling Layer                   │
        │                                                         │
        └────────────────────────────────────────────────────────┘
                          Direct P2P Connection
                          (Audio + Video Streams)
```

### Key Components

1. **PeerConnectionFactory**: Initializes WebRTC engine with hardware acceleration
2. **PeerConnection**: Manages peer-to-peer connection with ICE/STUN
3. **Media Stream**: Captures camera (1280x720@30fps) and microphone
4. **Video Renderers**: 
   - Remote video (full-screen)
   - Local video (draggable PiP)
5. **Signaling**: Firebase Firestore for SDP and ICE candidate exchange

### Signaling Flow

```
Offerer (First User)              Firestore              Answerer (Second User)
      │                               │                            │
      ├──── Create Room ──────────────┤                            │
      │                               │                            │
      ├──── Create Offer ─────────────┤                            │
      │     (SDP + ICE candidates)    │                            │
      │                               │◄──── Join Room ────────────┤
      │                               │                            │
      │                               ├──── Send Offer ───────────►│
      │                               │                            │
      │                               │◄──── Create Answer ────────┤
      │◄──── Receive Answer ──────────┤      (SDP + ICE)          │
      │                               │                            │
      └───────────────────────────────┴────────────────────────────┘
                   P2P Connection Established
```

---

## 🚀 Setup Instructions

### Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: 17 or higher
- **Android SDK**: API Level 24+ (Android 7.0+)
- **Firebase Project**: With Firestore enabled

### Step 1: Clone the Repository

```bash
git clone https://github.com/yourusername/WebRTCDemoApp1234.git
cd WebRTCDemoApp1234
```

### Step 2: Firebase Setup (Detailed)

This app uses **Firebase Firestore** for WebRTC signaling (exchanging SDP offers/answers and ICE candidates). Follow these steps carefully:

#### 2.1 Create a Firebase Project

1. **Navigate to Firebase Console**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Sign in with your Google account

2. **Create a New Project**
   - Click **"Add project"** or **"Create a project"**
   - Enter project name (e.g., "WebRTC Demo App")
   - Click **Continue**

3. **Google Analytics (Optional)**
   - Choose whether to enable Google Analytics
   - For this demo, you can disable it or use the default account
   - Click **Create project**
   - Wait for project creation to complete (~30 seconds)
   - Click **Continue** when ready

#### 2.2 Add Android App to Firebase

1. **Register Your App**
   - In the Firebase Console, click the **Android icon** (or "Add app" → Android)
   - Enter the package name: `com.fasialnaseer.dev.webrtc`
     - ⚠️ **Important**: This must match exactly (check `app/build.gradle.kts` line 9)
   - **App nickname**: "WebRTC Demo" (optional)
   - **Debug signing certificate** (optional, can skip for now)
   - Click **Register app**

2. **Download Configuration File**
   - Download the `google-services.json` file
   - Save it to a location you can easily find (e.g., Downloads folder)
   - Click **Next**

3. **Add google-services.json to Your Project** ⚠️ **CRITICAL STEP**

   The `google-services.json` file **must** be placed in the correct location for Firebase to work.

   **Correct Project Structure:**
   ```
   WebRTCDemoApp1234/
   ├── app/
   │   ├── google-services.json    ← Place it HERE
   │   ├── build.gradle.kts
   │   ├── proguard-rules.pro
   │   └── src/
   ├── gradle/
   ├── build.gradle.kts
   └── settings.gradle.kts
   ```

   **Method 1: Using File Explorer/Finder (Easiest)**
   - Locate your downloaded `google-services.json` file (usually in `Downloads` folder)
   - Navigate to your project directory: `WebRTCDemoApp1234/app/`
   - **Drag and drop** or **copy** the file into the `app/` folder
   - If a placeholder `google-services.json` already exists, **replace it**

   **Method 2: Using Command Line**
   ```bash
   # Navigate to your project directory
   cd /Users/mac/Downloads/WebRTCDemoApp1234
   
   # Copy the file from Downloads to app directory
   cp ~/Downloads/google-services.json ./app/
   
   # Verify the file is in the correct location
   ls -la app/google-services.json
   ```

   **Method 3: Using Android Studio**
   - In Android Studio, switch to **Project** view (not Android view)
   - Right-click on the `app` folder
   - Select **Paste** or **Show in Finder/Explorer**
   - Copy the `google-services.json` file into this directory
   - Android Studio should automatically detect the file

   **Verify Correct Placement:**
   - ✅ File path should be: `app/google-services.json`
   - ✅ File should be at the same level as `app/build.gradle.kts`
   - ❌ NOT in `app/src/` (wrong location)
   - ❌ NOT in project root `WebRTCDemoApp1234/` (wrong location)

   **Check File Contents (Optional):**
   The file should contain JSON with your Firebase project details:
   ```json
   {
     "project_info": {
       "project_number": "...",
       "project_id": "your-project-id",
       ...
     },
     "client": [
       {
         "client_info": {
           "android_client_info": {
             "package_name": "com.fasialnaseer.dev.webrtc"
           }
         }
       }
     ]
   }
   ```

   **Common Mistakes to Avoid:**
   - ⚠️ Placing file in wrong directory (will cause "FirebaseApp not initialized" error)
   - ⚠️ Not replacing the placeholder file with your actual downloaded file
   - ⚠️ Package name mismatch between Firebase Console and `build.gradle.kts`

4. **Skip Firebase SDK steps** (already configured in the project)
   - The Firebase SDK dependencies are already added in `build.gradle.kts`
   - Click **Next** → **Continue to console**

#### 2.3 Enable Cloud Firestore Database

1. **Navigate to Firestore**
   - In Firebase Console, go to **Build** → **Firestore Database** (left sidebar)
   - Click **Create database**

2. **Choose Starting Mode**
   - Select **"Start in test mode"** (for development)
     ```
     Test mode: Allows all reads/writes for 30 days
     ⚠️ Remember to update rules before production!
     ```
   - Click **Next**

3. **Select Firestore Location**
   - Choose a Cloud Firestore location (e.g., `us-central` or closest to you)
   - ⚠️ **Note**: This cannot be changed later
   - Click **Enable**
   - Wait for database provisioning (~1-2 minutes)

4. **Verify Database is Active**
   - You should see an empty Firestore database with "Start collection" option
   - The database is now ready for use!

#### 2.4 Configure Firestore Security Rules (Important!)

By default, test mode allows open access for 30 days. For production or extended development, update the rules

3. **Publish Rules**
   - Click **Publish**
   - ⚠️ **Production Note**: The `if true` rule allows anyone to access your Firestore. For production:
     - Implement Firebase Authentication
     - Add proper validation and user-based access control
     - Limit read/write operations by user authentication

#### 2.5 Firebase Configuration Checklist

Before proceeding, verify:

- ✅ Firebase project created
- ✅ Android app registered with package name `com.fasialnaseer.dev.webrtc`
- ✅ `google-services.json` downloaded and placed in `app/` directory
- ✅ Cloud Firestore enabled
- ✅ Firestore security rules configured
- ✅ Firebase Console shows Firestore database is active

#### Troubleshooting Firebase Setup

| Issue | Solution |
|-------|----------|
| "google-services.json not found" | Ensure file is at `app/google-services.json` (not in subdirectories) |
| "Default FirebaseApp is not initialized" | Clean and rebuild: `./gradlew clean build` |
| "PERMISSION_DENIED: Missing or insufficient permissions" | Check Firestore security rules (see step 2.4) |
| "FirebaseApp initialization unsuccessful" | Verify package name matches exactly in Firebase and `build.gradle.kts` |

---

### Step 3: Build and Run

```bash
# Open in Android Studio
# OR build from command line:
./gradlew assembleDebug

# Install on device
./gradlew installDebug
```

### Step 4: Grant Permissions

On first launch, the app will request:
- 📸 **Camera** permission
- 🎤 **Microphone** permission

### Step 5: Start a Video Call

1. **First User**: Enter a Room ID (e.g., "room123") and tap "Join the Call"
2. **Second User**: Enter the **same Room ID** on another device and join
3. Video call will automatically establish!

---

## 📁 Project Structure

```
app/src/main/java/com/faisalnaseer/dev/webrtc/
├── Application.kt              # Application class with Timber initialization
├── MainActivity.kt             # Main entry point
├── navigation/
│   └── AppNavigation.kt       # Navigation setup and routes
├── screens/
│   ├── HomeScreen.kt          # Room ID input screen
│   ├── PermissionScreen.kt    # Permission request UI
│   └── VideoCallScreen.kt     # Main WebRTC video call implementation
└── theme/
    ├── Color.kt               # Color definitions
    ├── Theme.kt               # Material3 theme
    └── Type.kt                # Typography definitions
```

### Key Files

- **`VideoCallScreen.kt`**: Core WebRTC implementation (~520 lines)
  - PeerConnectionFactory initialization
  - Local/remote media stream handling
  - SDP offer/answer exchange
  - ICE candidate management
  - Firebase signaling integration

- **`AppNavigation.kt`**: Jetpack Compose navigation
  - Permission flow
  - Home screen
  - Video call screen with room ID

---

## 🔐 Permissions

### Required Permissions (AndroidManifest.xml)

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.RECORD_AUDIO"/>

<uses-feature
    android:name="android.hardware.camera"
    android:required="false" />
```

### Runtime Permission Handling

The app uses **Accompanist Permissions** library for elegant permission requests with:
- Clear explanation of why permissions are needed
- Direct link to app settings if denied
- User-friendly UI with Material3 design

---

## 🔥 Signaling Implementation

### Firebase Firestore Structure

```
rooms (collection)
  └── {roomID} (document)
      ├── participantCount: number
      ├── type: "offer" | "answer"
      ├── sdpOffer: string (SDP description)
      ├── sdpAnswer: string (SDP description)
      ├── iceOffer: array of ICE candidates
      └── iceAnswer: array of ICE candidates
```

### ICE/STUN Servers

```kotlin
val stunUrls = listOf(
    "stun:stun1.l.google.com:19302",
    "stun:stun2.l.google.com:19302"
)
```

### Room Capacity

- Maximum **2 participants** per room
- Automatic capacity check before joining
- Toast notification if room is full

---

## 📱 Screenshots

> Add screenshots of your application here

- Home Screen with Room ID input
- Permission Request Screen
- Active Video Call with PiP local preview

---

## 🧪 Testing

### Device Requirements

- Physical Android device (API 24+) with camera and microphone
- Two devices required to test video calling functionality
- Stable internet connection

### Testing Steps

1. Install app on two Android devices
2. Grant camera and microphone permissions on both
3. Enter same Room ID on both devices
4. Verify video and audio transmission

---

## 🐛 Known Issues

- First-time Firebase connection may take a few seconds
- Ensure both devices have stable internet for ICE candidate exchange

---

## 🔧 Build Configuration

### Gradle Files

- **Root `build.gradle.kts`**: Project-level configuration
- **App `build.gradle.kts`**: Module dependencies and SDK versions
- **`gradle/libs.versions.toml`**: Centralized version management

### Build Variants

- **Debug**: Development build with logging enabled
- **Release**: Production build with ProGuard (configure as needed)

---

## 📄 License

```
Copyright 2025 Faisal Naseer

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 👨‍💻 Author

**Faisal Naseer**
- GitHub: [@faisalnaseer](https://github.com/Faisal-Naseer)

---

## 🙏 Acknowledgments

- [WebRTC.org](https://webrtc.org/) for the official WebRTC implementation
- [Firebase](https://firebase.google.com/) for real-time signaling infrastructure
- [Jetpack Compose](https://developer.android.com/jetpack/compose) for modern Android UI
- Android WebRTC community for maintaining production-ready prebuilt libraries

---

## 📞 Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Contact: [f.naseer4@gmail.com]

---

**Built with ❤️ using Kotlin and Jetpack Compose**

