# SECURITY AUDIT & HARDENING REPORT — POCKET-MEDIA

## 1. Security Architecture Summary
PocketMedia operates as a phone-hosted media and static web server. Security controls have been hardened to protect local user storage, private credentials, and network communication.

---

## 2. Security Threat Matrix & Mitigations

| Threat Vector | Severity | Hardening & Mitigation Implemented |
| :--- | :--- | :--- |
| **Directory Traversal** | High | `WebsiteServerEngine.kt` verifies `targetFile.canonicalPath.startsWith(rootDir.canonicalPath)` before serving any file, blocking `../` traversal attacks. |
| **ZIP Slip Extraction** | Critical | `ZipImporter.kt` validates `outputFile.canonicalPath.startsWith(targetDir.canonicalPath)` for every ZIP entry, throwing a `SecurityException` if an archive entry attempts path escaping. |
| **Plaintext Secret Exposure** | High | `SecurityManager.kt` utilizes `EncryptedSharedPreferences` backed by Android Keystore AES256-GCM master keys. Passwords are stored as SHA-256 digests with random salts. |
| **Unauthenticated Origin Exposure** | High | Backend origin servers (Media :8080, Website :8081) bind to loopback (`127.0.0.1`), exposing only the reverse proxy (`127.0.0.1:8787`) to external connections. |
| **Unverified Public URLs** | Medium | `CloudflareQuickTunnelEngine.kt` performs an external HTTP GET reachability probe before marking a public tunnel `CONNECTED`, preventing fake URL creation. |
| **Credential Leakage in Logs** | Medium | `AccessLogDao` and `LoggerRepository` log request paths, client IP, status code, and duration while filtering request headers and auth payloads. |

---

## 3. Storage & Permissions Hygiene
- **Storage Access Framework (SAF):** SAF document URIs are requested with persistable read/write permissions via `ContentResolver.takePersistableUriPermission()`.
- **All Files Access (`MANAGE_EXTERNAL_STORAGE`):** Checked via `Environment.isExternalStorageManager()` on Android 11+ (API 30+) and prompted explicitly via `Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`.
- **Scoped Media Permissions:** Requests `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, and `READ_MEDIA_AUDIO` on Android 13+ (API 33+).

---

## 4. Security Verification
- **Unit Tests:** `SecurityAndZipUnitTest.kt` validates ZIP Slip path traversal rejection and byte range request headers.
- **Verification Command:** `./gradlew test` (2 passed, 0 failed).
