# FEATURE ROADMAP — POCKET-MEDIA

This document details implemented features and planned roadmap enhancements for **PocketMedia**.

---

## Implemented Core Features

### 1. Media Hosting Engine
- [x] Multi-folder SAF tree picker with URI permission persistence.
- [x] Asynchronous recursive media scanner (`MediaScannerRepository.kt`).
- [x] Room indexing of images, video, audio, and documents.
- [x] HTTP Range requests (206 Partial Content) streaming on port 8080.
- [x] Instant search, filtering by media type, and live preview modal.

### 2. Website Hosting Platform
- [x] Static website ZIP archive import (`ZipImporter.kt`).
- [x] ZIP Slip & directory traversal protection (`canonicalPath.startsWith(root)`).
- [x] Embedded HTTP static site hosting on port 8081.
- [x] In-app WebView Live Preview (`WebsitePreviewScreen.kt`) with Desktop/Mobile viewport toggle.

### 3. Reverse Proxy & PublicHost Tunnels
- [x] Local Reverse Proxy (`ReverseProxyEngine.kt`) listening on `127.0.0.1:8787` routing `/media/` and `/website/`.
- [x] Pure Kotlin Cloudflare Quick Tunnel Engine (`CloudflareQuickTunnelEngine.kt`).
- [x] Automated public URL reachability health verification.

### 4. Diagnostics & Security
- [x] 1-Tap Network & Server Diagnostics (`NetworkDiagnosticsManager.kt`).
- [x] Mobile carrier CGNAT detection (RFC 6598 `100.64.0.0/10` block).
- [x] Android Keystore & EncryptedSharedPreferences (`SecurityManager.kt`).
- [x] Foreground Service (`PocketMediaHostingService.kt`) with persistent notification.

---

## Planned Future Enhancements

1. **Auto-TLS / Self-Signed HTTPS Certificates:**
   - On-device TLS certificate generator (`https://192.168.x.x:8443`) for local encrypted Wi-Fi hosting.
2. **Real-time Bandwidth Analytics Chart:**
   - Live network throughput charts (MB/s upload/download) in `HomeScreen.kt`.
3. **WebDAV / SMB Storage Share Engine:**
   - Mount phone storage as a local network drive on PC/Mac/Smart TV.
4. **On-The-Fly Video Transcoding:**
   - Real-time video resolution downscaling (1080p -> 720p/480p) via Android MediaCodec hardware encoders for slow mobile connections.
5. **Expiring QR Share Tokens:**
   - Time-bounded QR code access tokens for temporary media link sharing.
