package com.pocketmedia.app.server

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.pocketmedia.app.database.dao.ServerDao
import com.pocketmedia.app.database.entity.ServerEntity
import com.pocketmedia.app.publichost.CloudflareQuickTunnelEngine
import com.pocketmedia.app.server.mediaserver.MediaServerEngine
import com.pocketmedia.app.server.reverseproxy.ReverseProxyEngine
import com.pocketmedia.app.server.websiteserver.WebsiteServerEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.net.HttpURLConnection
import java.net.ServerSocket
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

enum class HostingState {
    STOPPED,
    VALIDATING,
    STARTING_SERVICE,
    STARTING_MEDIA,
    STARTING_WEBSITE,
    STARTING_PROXY,
    VERIFYING,
    RUNNING,
    STOPPING,
    ERROR
}

@Singleton
class HostingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mediaServerEngine: MediaServerEngine,
    private val websiteServerEngine: WebsiteServerEngine,
    private val reverseProxyEngine: ReverseProxyEngine,
    private val quickTunnelEngine: CloudflareQuickTunnelEngine,
    private val serverDao: ServerDao
) {
    private val _hostingState = MutableStateFlow(HostingState.STOPPED)
    val hostingState: StateFlow<HostingState> = _hostingState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val mutex = Mutex()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    suspend fun startAll(mediaPort: Int = 8080, websitePort: Int = 8081, proxyPort: Int = 8787): Boolean = mutex.withLock {
        if (_hostingState.value == HostingState.RUNNING || _hostingState.value == HostingState.STARTING_PROXY) {
            return true
        }

        try {
            // 1. VALIDATING
            _hostingState.value = HostingState.VALIDATING
            _errorMessage.value = null

            if (!isPortAvailable(mediaPort) && !mediaServerEngine.isRunning()) {
                throw IllegalStateException("Media port $mediaPort is already in use by another application.")
            }
            if (!isPortAvailable(websitePort) && !websiteServerEngine.isRunning()) {
                throw IllegalStateException("Website port $websitePort is already in use by another application.")
            }
            if (!isPortAvailable(proxyPort) && !reverseProxyEngine.isRunning()) {
                throw IllegalStateException("Proxy port $proxyPort is already in use by another application.")
            }

            // 2. STARTING_SERVICE
            _hostingState.value = HostingState.STARTING_SERVICE
            val intent = Intent(context, PocketMediaHostingService::class.java).apply {
                action = PocketMediaHostingService.ACTION_START_ALL
            }
            ContextCompat.startForegroundService(context, intent)

            // 3. STARTING_MEDIA
            _hostingState.value = HostingState.STARTING_MEDIA
            mediaServerEngine.startServer(mediaPort, context) { null }

            // 4. STARTING_WEBSITE
            _hostingState.value = HostingState.STARTING_WEBSITE
            val defaultWebsiteDir = File(context.filesDir, "hosted_websites/default").apply { if (!exists()) mkdirs() }
            websiteServerEngine.startServer(websitePort, defaultWebsiteDir)

            // 5. STARTING_PROXY
            _hostingState.value = HostingState.STARTING_PROXY
            reverseProxyEngine.startProxy(proxyPort, mediaPort, websitePort)

            // 6. VERIFYING
            _hostingState.value = HostingState.VERIFYING
            var verified = false
            for (attempt in 1..5) {
                if (verifyHealthEndpoint("http://127.0.0.1:$proxyPort/health")) {
                    verified = true
                    break
                }
                delay(200)
            }

            if (!verified) {
                throw IllegalStateException("Server health check failed on http://127.0.0.1:$proxyPort/health")
            }

            // 7. RUNNING
            val now = System.currentTimeMillis()
            serverDao.insertOrUpdate(ServerEntity(serverName = "Media Server", serverType = "MEDIA", port = mediaPort, runningState = "RUNNING", updatedAt = now))
            serverDao.insertOrUpdate(ServerEntity(serverName = "Website Server", serverType = "WEBSITE", port = websitePort, runningState = "RUNNING", updatedAt = now))
            serverDao.insertOrUpdate(ServerEntity(serverName = "Reverse Proxy", serverType = "PROXY", port = proxyPort, runningState = "RUNNING", updatedAt = now))

            _hostingState.value = HostingState.RUNNING
            true
        } catch (e: Exception) {
            // Rollback on partial startup failure
            rollbackStartup()
            _errorMessage.value = e.localizedMessage ?: "Startup failed"
            _hostingState.value = HostingState.ERROR
            false
        }
    }

    suspend fun stopAll(): Boolean = mutex.withLock {
        _hostingState.value = HostingState.STOPPING
        try {
            quickTunnelEngine.stopQuickTunnel()
            reverseProxyEngine.stopProxy()
            websiteServerEngine.stopServer()
            mediaServerEngine.stopServer()

            val intent = Intent(context, PocketMediaHostingService::class.java).apply {
                action = PocketMediaHostingService.ACTION_STOP_ALL
            }
            context.startService(intent)

            val now = System.currentTimeMillis()
            serverDao.updateRunningState("MEDIA", "STOPPED", now)
            serverDao.updateRunningState("WEBSITE", "STOPPED", now)
            serverDao.updateRunningState("PROXY", "STOPPED", now)

            _hostingState.value = HostingState.STOPPED
            true
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Stop failed"
            _hostingState.value = HostingState.ERROR
            false
        }
    }

    private fun rollbackStartup() {
        try {
            quickTunnelEngine.stopQuickTunnel()
            reverseProxyEngine.stopProxy()
            websiteServerEngine.stopServer()
            mediaServerEngine.stopServer()
        } catch (_: Exception) {}
    }

    private fun isPortAvailable(port: Int): Boolean {
        return try {
            ServerSocket(port).use { true }
        } catch (_: Exception) {
            false
        }
    }

    private fun verifyHealthEndpoint(urlString: String): Boolean {
        return try {
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 1000
            conn.readTimeout = 1000
            conn.requestMethod = "GET"
            conn.responseCode in 200..399
        } catch (_: Exception) {
            false
        }
    }
}
