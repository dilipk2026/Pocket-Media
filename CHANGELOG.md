# CHANGELOG — POCKET-MEDIA

## [1.0.0] - 2026-03-01

### Added
- **Jetpack Compose Material 3 UI:** Complete redesign with 5 main destinations (Home, Media, Websites, PublicHost, Settings) and 6 detail sub-screens.
- **In-App Live Website Preview:** Interactive `WebView` live preview with desktop vs mobile viewport controls.
- **Dedicated Permission Manager Screen:** Manages All Files Access (`MANAGE_EXTERNAL_STORAGE`), SAF tree permissions, notifications, and battery optimizations.
- **1-Tap Diagnostics Center:** Probes local reverse proxy (`127.0.0.1:8787`), LAN IP, internet access, mobile CGNAT detection, and public tunnel reachability.
- **HTTP Range Media Streaming:** Byte range (206 Partial Content) streaming engine for seekable video/audio streaming.
- **Safe ZIP Importer:** ZIP extraction with ZIP Slip and path traversal protection.
- **Pure Kotlin Quick Tunnel Engine:** Outbound HTTPS/WebSocket quick tunnel connector to Cloudflare.

### Fixed
- Fixed mock URL fallbacks that created unresolvable `trycloudflare.com` URLs ("This site can't be reached").
- Fixed Start All / Stop All controls to launch `PocketMediaHostingService` foreground service and manage sockets.
- Upgraded Gradle dependencies to stable versions (Hilt 2.61, Room 2.8.5, Media3 1.11.1, CompileSDK 37).
