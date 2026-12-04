# PocketMedia — Android Personal Media & Website Hosting Server

PocketMedia transforms an Android smartphone into a personal media hosting server and static website hosting platform.

---

## Key Features

- **Media Server (Port 8080):** HTTP 206 Partial Content Range streaming for video, audio, images, and documents.
- **Website Server (Port 8081):** Static website hosting for HTML, CSS, JS, SVG, and font assets imported from ZIP archives.
- **Reverse Proxy (127.0.0.1:8787):** Local reverse proxy routing `/media/` and `/website/` traffic without memory buffering.
- **PublicHost Quick Tunnel:** Free HTTPS public access via Cloudflare Quick Tunnel without requiring VPS, root, or Termux.
- **Live Website Preview:** In-app WebView live preview screen with desktop and mobile viewport controls.
- **Permission Manager:** Dedicated screen managing Storage Access Framework (SAF), All Files Access (`MANAGE_EXTERNAL_STORAGE`), and battery optimization permissions.
- **1-Tap Diagnostics Center:** Real-time probes testing local reverse proxy, LAN IP, internet access, cellular CGNAT detection, and public tunnel reachability.

---

## Technical Stack
- **Language:** Kotlin 2.0+ (JVM 17 Target)
- **UI Framework:** Jetpack Compose + Material 3 Design System
- **Architecture:** Clean Architecture + MVVM + Repository Pattern
- **Database:** Room SQLite 2.8.5 (7 Entities & DAOs)
- **Dependency Injection:** Hilt 2.61
- **Preferences:** DataStore Preferences 1.3.0
- **Background Execution:** Android Foreground Service (`dataSync` type)

---

## Quick Start
1. Build the APK: `./gradlew assembleDebug`
2. Install APK on Android device running Android 8.0+ (API 26+).
3. Open PocketMedia and grant Storage Access.
4. Tap **Start All** to launch the hosting service.
