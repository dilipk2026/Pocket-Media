# USER GUIDE — POCKET-MEDIA

## 1. Getting Started

### Starting Local Hosting Services
1. Launch PocketMedia.
2. Tap **Start All** on the Dashboard.
3. The persistent notification will confirm: `PocketMedia Server Active`.

---

## 2. Media Hosting
1. Navigate to the **Media** tab.
2. Tap **+** to select a media folder using the Storage Access Framework (SAF).
3. Indexed video, audio, and image files will appear in the library list.
4. Tap any file to view details or trigger a live preview stream endpoint (`http://127.0.0.1:8787/media/<id>`).

---

## 3. Website Hosting & Live Preview
1. Navigate to the **Websites** tab.
2. Tap **+** and select a static website ZIP archive.
3. Once imported, tap **Live Preview** to open the in-app WebView browser.
4. Toggle between Mobile (360dp) and Desktop viewports, or tap **Open in Browser** to test in Chrome.

---

## 4. PublicHost (Cloudflare Quick Tunnel)
1. Navigate to the **PublicHost** tab.
2. Tap **Connect Tunnel**.
3. Once verified, copy or share the HTTPS public URL.

---

## 5. Diagnostics & Permissions
- Tap **Run Network & Server Diagnostics** on the Dashboard or Settings to perform real-time health checks on ports 8080, 8081, 8787, LAN IP, and mobile CGNAT.
- Tap **Permission Manager** in Settings to manage All Files Access (`MANAGE_EXTERNAL_STORAGE`) and battery optimization settings.
