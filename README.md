![Developer Dilip](https://img.shields.io/badge/Developer-Dilip-6366F1?style=for-the-badge&logo=github&logoColor=white)
![Version v1.0.0](https://img.shields.io/badge/Version-v1.0.0-10B981?style=for-the-badge)
![Android SDK 35](https://img.shields.io/badge/Android-SDK%2035-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java 17 / Kotlin](https://img.shields.io/badge/Language-Java%2017%20%2F%20Kotlin-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Compose Material 3](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![License MIT](https://img.shields.io/badge/License-MIT-6366F1?style=for-the-badge)

# 📱 PocketMedia 3.0 — Jetpack Compose Phone-Only PublicHost Platform

**PocketMedia 3.0** (Version: **1.0.0**, Build: **1**) transforms an Android smartphone into a professional **Phone-Only Public Web & Media Hosting Server** with a modern **Jetpack Compose + Material 3 UI**.

> **Core Requirement: ALL HOSTING RUNS DIRECTLY ON THE ANDROID PHONE.**
> The Android phone is the 100% origin server, storage device, application controller, and media processor. Zero VPS or cloud hosting required.

---

## ⚡ Free Cloudflare Quick Tunnel (No Login / No Account)

PocketMedia 3.0 supports **Cloudflare Quick Tunnel** allowing instant public hosting without registration, tokens, or custom domains:

- **Local Reverse Proxy (`LocalReverseProxy.java`):** Listens locally on `127.0.0.1:8787` and reverse-proxies requests:
  - `/media/` ➔ `http://127.0.0.1:8080` (Media Server)
  - `/website/` or root ➔ `http://127.0.0.1:8081` (Website Server)
  - Serves an interactive PocketMedia Portal landing page on `/` with 1-tap navigation buttons.
- **Process & Service Manager (`CloudflaredProcessManager.kt` & `QuickTunnelService.kt`):** Executes `cloudflared tunnel --url http://127.0.0.1:8787` and automatically parses the generated `https://<RANDOM-NAME>.trycloudflare.com` public HTTPS address in real-time.
- **Jetpack Compose UI (`QuickTunnelScreen.kt` & `QuickTunnelViewModel.kt`):** Displays generated public URL, 1-tap Copy / Share / Open buttons, live process console logs, and Start/Stop controls.

---

## 🎨 Jetpack Compose + Material 3 Application Architecture

PocketMedia 3.0 incorporates a modern Kotlin Jetpack Compose UI architecture while preserving the existing working Java backend servers:

- **Compose Application Entry (`ComposeMainActivity.kt`):** Android activity hosting `PocketMediaTheme` and Navigation Compose.
- **Theme & Palette (`com.pocketmedia.app.ui.theme`):** `Color.kt` and `Theme.kt` with Material 3 dynamic color palettes and Indigo/Emerald accent styling.
- **Compose Navigation Graph (`PocketMediaNavGraph.kt`):** Navigation Compose host linking bottom navigation items to Compose screens.
- **Compose Screens (`com.pocketmedia.app.ui.screens`):**
  - `HomeScreen.kt`: Platform overview, PublicHost banner, and origin server status cards.
  - `PublicHostDashboardScreen.kt`: Real-time 7-Row Status Indicators (Internet, Media Server 8080, Website Server 8081, LAN Access, Direct Access, Mode B Relay, HTTPS), Cloudflare Tunnel Control Card, Reverse Tunnel Control Card, and Diagnostic Test Runner.
  - `QuickTunnelScreen.kt`: Free Cloudflare Quick Tunnel console with 1-tap Copy/Share URL buttons and live logs.
  - `MediaServerHubScreen.kt`: Photos/videos gallery, playlists, SAF folder trees, and Port 8080 streaming stats.
  - `WebsiteHostingHubScreen.kt`: Hosted website templates, web code editor launcher, and Port 8081 controls.

---

## ☁️ Cloudflare Tunnel (`cloudflared`) Integration

PocketMedia 3.0 incorporates official Cloudflare Tunnel integration for named tunnels:

- **Cloudflare Credentials & Hostnames (`CloudflareCredentialManager.java` & `CloudflareTunnelConfig.java`):**
  - Securely stores Cloudflare Tunnel Tokens obtained from the Cloudflare Dashboard (`cloudflared tunnel run --token <TOKEN>`).
  - Generates official YAML ingress configuration for multi-hostname routing:
    - `media.domain.com` ➔ `http://127.0.0.1:8080`
    - `www.domain.com` ➔ `http://127.0.0.1:8081`
    - Catch-all ➔ `http_status:404`
- **Cloudflare Tunnel Daemon (`CloudflareTunnelService.java` & `CloudflaredManager.java`):** Android Foreground Service (`dataSync`) managing tunnel process lifecycle and registration with Cloudflare edge network.
- **Cloudflare Diagnostics (`CloudflareTunnelDiagnostics.java`):** Evaluates local origin server health on Ports 8080 & 8081, token validity, and connection states (`NOT_CONFIGURED`, `INITIALIZING`, `CONNECTING`, `CONNECTED`, `RECONNECTING`, `FAILED`, `STOPPED`).

---

## 🛠️ Technical Stack & Architecture

- **Language:** Pure Java 17 & Kotlin
- **UI Architecture:** Jetpack Compose + Material 3, ViewModel + StateFlow, MVVM
- **Database:** Room Database v8 (20 Entities with non-destructive migrations)
- **Servers:** Embedded NanoHTTPD Servers (Ports 8080 & 8081)
- **Media Player:** AndroidX Media3 ExoPlayer
- **Image Engine:** Glide
- **QR Engine:** ZXing (`com.google.zxing:core:3.5.3`)

---

## 🚀 Getting Started & Installation

### Prerequisites
- Android device running **Android 8.0 (API 26)** or higher.
- Both Android host phone and client browser devices must be connected to the same Wi-Fi/LAN network or public internet.

### Building from Source
1. Clone the repository:
   ```bash
   git clone https://github.com/dilipk2026/PocketMedia.git
   cd PocketMedia
   ```
2. Open the project in **Android Studio**.
3. Build & run the debug or release APK:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 📜 License

Distributed under the **MIT License**. See `LICENSE` for details.
