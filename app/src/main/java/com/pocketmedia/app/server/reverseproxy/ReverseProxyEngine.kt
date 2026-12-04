package com.pocketmedia.app.server.reverseproxy

import fi.iki.elonen.NanoHTTPD
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReverseProxyEngine @Inject constructor() {
    private var proxyServer: EmbeddedProxyServer? = null

    @Synchronized
    fun startProxy(proxyPort: Int = 8787, mediaPort: Int = 8080, websitePort: Int = 8081) {
        stopProxy()
        proxyServer = EmbeddedProxyServer(proxyPort, mediaPort, websitePort).apply {
            start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
        }
    }

    @Synchronized
    fun stopProxy() {
        proxyServer?.stop()
        proxyServer = null
    }

    fun isRunning(): Boolean = proxyServer?.isAlive == true

    private class EmbeddedProxyServer(
        port: Int,
        private val mediaPort: Int,
        private val websitePort: Int
    ) : NanoHTTPD("0.0.0.0", port) {

        override fun serve(session: IHTTPSession): Response {
            val uri = session.uri

            // Health check endpoint
            if (uri == "/health" || uri == "/health/") {
                return newFixedLengthResponse(Response.Status.OK, "application/json", "{\"status\":\"OK\",\"server\":\"ReverseProxy\"}")
            }

            val targetPort: Int
            val targetPath: String

            if (uri.startsWith("/media/")) {
                targetPort = mediaPort
                targetPath = uri.removePrefix("/media")
            } else if (uri.startsWith("/website/")) {
                targetPort = websitePort
                targetPath = uri.removePrefix("/website")
            } else {
                targetPort = websitePort
                targetPath = uri
            }

            val query = if (session.queryParameterString != null) "?${session.queryParameterString}" else ""
            val targetUrl = "http://127.0.0.1:$targetPort$targetPath$query"

            return try {
                val url = URL(targetUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = session.method.name
                connection.connectTimeout = 5000
                connection.readTimeout = 15000

                // Forward request headers
                session.headers.forEach { (key, value) ->
                    if (!key.equals("host", ignoreCase = true)) {
                        connection.setRequestProperty(key, value)
                    }
                }

                val responseCode = connection.responseCode
                val responseStatus = Response.Status.lookup(responseCode) ?: Response.Status.OK
                val mimeType = connection.contentType ?: "application/octet-stream"
                val contentLength = connection.contentLengthLong

                val inputStream: InputStream = if (responseCode >= 400) connection.errorStream ?: connection.inputStream else connection.inputStream

                val response = newFixedLengthResponse(responseStatus, mimeType, inputStream, contentLength)

                // Forward response headers
                connection.headerFields.forEach { (key, values) ->
                    if (key != null && !key.equals("Transfer-Encoding", ignoreCase = true)) {
                        response.addHeader(key, values.joinToString(","))
                    }
                }

                response
            } catch (e: Exception) {
                newFixedLengthResponse(Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, "Proxy Error: ${e.message}")
            }
        }
    }
}
