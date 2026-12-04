# ARCHITECTURE & SYSTEM DESIGN — POCKET-MEDIA

## 1. System Topology

```
+-------------------------------------------------------------------------------+
|                             Android Smartphone                                |
|                                                                               |
|  +-----------------------+     +-------------------+     +-----------------+  |
|  | MediaServerEngine     |     |WebsiteServerEngine|     | Cloudflare      |  |
|  | Port 8080 (SAF Files) |     | Port 8081 (ZIPs)  |     | QuickTunnelEng  |  |
|  +-----------+-----------+     +---------+---------+     +--------+--------+  |
|              ^                           ^                        |           |
|              |                           |                        |           |
|  +-----------+---------------------------+-----------+            |           |
|  | ReverseProxyEngine (127.0.0.1:8787)             | <----------+           |
|  +---------------------------------------------------+                        |
|                                                                               |
|  +-------------------------------------------------------------------------+  |
|  | PocketMediaHostingService (Android Foreground Service)                  |  |
|  +-------------------------------------------------------------------------+  |
|                                                                               |
|  +-------------------+     +------------------------+     +---------------+  |
|  | Room SQLite DB    |     | DataStore Preferences  |     | Compose M3 UI |  |
|  +-------------------+     +------------------------+     +---------------+  |
+-------------------------------------------------------------------------------+
```

---

## 2. Package Architecture

```
com.pocketmedia.app/
├── ComposeMainActivity.kt        # Single Activity Launcher (@AndroidEntryPoint)
├── PocketMediaApplication.kt     # Hilt Application (@HiltAndroidApp)
├── database/
│   ├── PocketMediaDatabase.kt    # Room SQLite DB (v1, 7 Entities)
│   ├── dao/                      # ServerDao, WebsiteDao, MediaFolderDao, MediaFileDao, TunnelDao, AccessLogDao, AppSettingsDao
│   └── entity/                   # ServerEntity, WebsiteEntity, MediaFolderEntity, MediaFileEntity, TunnelEntity, AccessLogEntity, AppSettingsEntity
├── datastore/
│   └── PocketMediaPreferences.kt # DataStore Preferences Manager
├── di/
│   └── DatabaseModule.kt         # Hilt Database & Preferences Provider Module
├── network/
│   └── NetworkDiagnosticsManager.kt # Network Diagnostics, LAN IP & CGNAT Detection
├── publichost/
│   ├── CloudflareQuickTunnelEngine.kt # Pure Kotlin Outbound Quick Tunnel Connector
│   └── CloudflaredNativeController.kt # Native Executable Process Controller
├── security/
│   ├── SecurityManager.kt        # Keystore EncryptedSharedPreferences & Password Hashing
│   └── PermissionManager.kt      # MANAGE_EXTERNAL_STORAGE & Media Permissions
├── server/
│   ├── PocketMediaHostingService.kt # Foreground Hosting Service
│   ├── mediaserver/MediaServerEngine.kt # 206 Partial Content Stream Engine
│   ├── websiteserver/WebsiteServerEngine.kt # Static Site Engine
│   ├── websiteserver/ZipImporter.kt # ZIP Slip & Traversal Protection
│   └── reverseproxy/ReverseProxyEngine.kt # Local Reverse Proxy
└── ui/
    ├── navigation/PocketMediaNavGraph.kt # Navigation Compose (11 Routes)
    ├── screens/                  # HomeScreen, MediaScreen, WebsitesScreen, PublicHostScreen, SettingsScreen, DiagnosticsScreen, AccessLogsScreen, StorageManagerScreen, SecurityScreen, AppInfoScreen, HelpScreen, WebsitePreviewScreen
    ├── theme/                    # Color, Theme, Type
    └── viewmodel/                # HomeViewModel, MediaViewModel, WebsitesViewModel, PublicHostViewModel, SettingsViewModel, DiagnosticsViewModel, AccessLogsViewModel
```

---

## 3. Data Flow & Reactive Single Source of Truth
1. UI Components observe immutable StateFlow states from ViewModels.
2. ViewModels observe Room DAOs and DataStore preferences.
3. User actions trigger suspend functions in ViewModels or send Intents to `PocketMediaHostingService`.
4. Server engines write request/response metrics to `AccessLogDao` and status changes to `ServerDao`/`TunnelDao`.
5. Room automatically emits updated query emissions back to ViewModels and UI.
