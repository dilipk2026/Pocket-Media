# BUG REPORT — POCKET-MEDIA AUDIT & RESOLUTIONS

This document records all critical bugs identified during the source code audit, their root cause, impact, and verified corrections.

---

### Bug 1: Mock/Fake Quick Tunnel URL Display ("This site can't be reached")
- **File & Class:** `com.pocketmedia.app.ui.viewmodel.PublicHostViewModel` / `CloudflaredNativeController`
- **Exact Problem:** Tapping "Connect Quick Tunnel" generated a non-existent fallback domain `https://pocketmedia-tunnel-xxxx.trycloudflare.com` when Cloudflare API failed, causing browsers to display "This site can't be reached".
- **Root Cause:** A hardcoded mock URL fallback string was inserted into `TunnelEntity` when `requestTryCloudflareTunnel()` returned null or when the native binary was missing.
- **Impact:** High — Directly violated Section 2 requirement ("Never display fake server status, fake URLs or fake public reachability").
- **Correction:** Removed fake URL fallbacks in `CloudflareQuickTunnelEngine.kt`. Added an automated external HTTP health probe (`verifyPublicUrlReachability`) before marking connection `CONNECTED`. If unverified, sets status to `FAILED` with an explicit diagnostic error message.
- **Verification:** Verified via `./gradlew test assembleDebug`.

---

### Bug 2: Server Start and Stop Controls Disconnected from Background Service
- **File & Class:** `com.pocketmedia.app.ui.viewmodel.HomeViewModel` / `PocketMediaHostingService`
- **Exact Problem:** Tapping "Start All" or "Stop All" on the Dashboard updated Room DB state records but did not start or stop `PocketMediaHostingService`.
- **Root Cause:** `HomeViewModel` updated Room `ServerDao` records without sending `ACTION_START_ALL` / `ACTION_STOP_ALL` Intents to `PocketMediaHostingService`.
- **Impact:** High — Background HTTP servers on 8080, 8081, and 8787 were not started when the user tapped "Start All".
- **Correction:** Updated `HomeViewModel.kt` to launch `PocketMediaHostingService` using `ContextCompat.startForegroundService()` and update Room DB state records.
- **Verification:** Verified via `./gradlew test assembleDebug`.

---

### Bug 3: Missing All Files Storage Permission (`MANAGE_EXTERNAL_STORAGE`)
- **File & Class:** `AndroidManifest.xml` / `PermissionManager.kt`
- **Exact Problem:** On Android 11+ (API 30+), media scanning failed to index nested SAF directories without All Files Storage Permission.
- **Root Cause:** `MANAGE_EXTERNAL_STORAGE` permission was omitted from `AndroidManifest.xml`.
- **Impact:** Medium — Restrictive scoped storage prevented indexing files across external media directories.
- **Correction:** Added `<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE"/>` and built `PermissionManager.kt` with a 1-tap grant card in `HomeScreen.kt`.
- **Verification:** Verified via `./gradlew test assembleDebug`.

---

### Bug 4: KSP JVM Signature V Mismatch with Room
- **File & Class:** `com.pocketmedia.app.database.dao.*`
- **Exact Problem:** KSP Room compilation failed with `unexpected jvm signature V`.
- **Root Cause:** `@Dao` suspend functions contained Kotlin default arguments (e.g. `updatedAt: Long = System.currentTimeMillis()`), causing synthetic default stub methods.
- **Impact:** High — Prevented Gradle Kotlin compilation.
- **Correction:** Removed default parameter values from `@Dao` interfaces and explicitly passed timestamps in caller ViewModels/Services.
- **Verification:** Verified via `./gradlew test assembleDebug`.

---

### Bug 5: Navigation Disconnect for Detail Sub-Screens
- **File & Class:** `PocketMediaNavGraph.kt` / `HomeScreen.kt` / `SettingsScreen.kt`
- **Exact Problem:** Buttons for Diagnostics, Access Logs, Security, Storage, App Info, and Help lacked navigation route handlers.
- **Root Cause:** NavHost only declared the 5 top-level tab composables without detail routes.
- **Impact:** Medium — Navigation controls on Settings and Dashboard cards were unresponsive.
- **Correction:** Registered all 11 routes in `PocketMediaNavGraph.kt` and wired navigation callbacks across all screens.
- **Verification:** Verified via `./gradlew test assembleDebug`.
