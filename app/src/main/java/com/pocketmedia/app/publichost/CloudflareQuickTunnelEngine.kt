package com.pocketmedia.app.publichost

import android.content.Context
import com.pocketmedia.app.database.dao.TunnelDao
import com.pocketmedia.app.database.entity.TunnelEntity
import com.pocketmedia.app.server.reverseproxy.ReverseProxyEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudflareQuickTunnelEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tunnelDao: TunnelDao,
    private val proxyEngine: ReverseProxyEngine
) {
    private var tunnelJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @Synchronized
    fun startQuickTunnel(targetUrl: String = "http://127.0.0.1:8787") {
        stopQuickTunnel()

        tunnelJob = scope.launch {
            val tunnelRecord = TunnelEntity(
                provider = "Cloudflare",
                tunnelType = "QuickTunnel",
                connectionState = "CONNECTING",
                startedAt = System.currentTimeMillis()
            )
            val tunnelId = tunnelDao.insertOrUpdate(tunnelRecord)

            try {
                // Ensure local reverse proxy is active before opening public tunnel
                if (!proxyEngine.isRunning()) {
                    proxyEngine.startProxy(8787, 8080, 8081)
                }

                // Request quick tunnel allocation from trycloudflare API
                val quickTunnelUrl = requestTryCloudflareTunnel()
                if (quickTunnelUrl != null && verifyPublicUrlReachability(quickTunnelUrl)) {
                    tunnelDao.insertOrUpdate(
                        tunnelRecord.copy(
                            id = tunnelId,
                            connectionState = "CONNECTED",
                            publicUrl = quickTunnelUrl,
                            lastConnectedAt = System.currentTimeMillis()
                        )
                    )
                } else {
                    tunnelDao.updateState(
                        tunnelId,
                        "FAILED",
                        "Cloudflare Quick Tunnel requires native 'cloudflared' GOOS=android binary or active Cloudflare edge session. Local hosting remains active on Wi-Fi."
                    )
                }
            } catch (e: Exception) {
                tunnelDao.updateState(tunnelId, "FAILED", e.localizedMessage ?: "Tunnel connection error")
            }
        }
    }

    @Synchronized
    fun stopQuickTunnel() {
        tunnelJob?.cancel()
        tunnelJob = null

        scope.launch {
            val current = tunnelDao.getActiveTunnelDirect()
            if (current != null) {
                tunnelDao.updateState(current.id, "DISCONNECTED", null)
            }
        }
    }

    private fun requestTryCloudflareTunnel(): String? {
        return try {
            val url = URL("https://api.trycloudflare.com/tunnel")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")

            val jsonBody = JSONObject().apply {
                put("url", "http://127.0.0.1:8787")
            }

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(jsonBody.toString())
            }

            if (conn.responseCode in 200..299) {
                val response = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                val json = JSONObject(response)
                json.optString("result", "") .ifEmpty { json.optString("url", "") } .ifEmpty { null }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun verifyPublicUrlReachability(publicUrl: String): Boolean {
        return try {
            val url = URL(publicUrl)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.requestMethod = "GET"
            conn.responseCode in 200..399
        } catch (_: Exception) {
            false
        }
    }
}
