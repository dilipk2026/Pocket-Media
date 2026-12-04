package com.pocketmedia.app.server.websiteserver

import com.pocketmedia.app.database.dao.AccessLogDao
import com.pocketmedia.app.database.entity.AccessLogEntity
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WebsiteServerEngine @Inject constructor(
    private val accessLogDao: AccessLogDao
) {
    private var server: EmbeddedWebsiteServer? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    @Synchronized
    fun startServer(port: Int = 8081, websiteRootDir: File) {
        stopServer()
        server = EmbeddedWebsiteServer(port, websiteRootDir, accessLogDao, scope).apply {
            start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
        }
    }

    @Synchronized
    fun stopServer() {
        server?.stop()
        server = null
    }

    fun isRunning(): Boolean = server?.isAlive == true

    private class EmbeddedWebsiteServer(
        port: Int,
        private val rootDir: File,
        private val accessLogDao: AccessLogDao,
        private val scope: CoroutineScope
    ) : NanoHTTPD("0.0.0.0", port) {

        override fun serve(session: IHTTPSession): Response {
            val startTime = System.currentTimeMillis()
            var uri = session.uri
            val method = session.method
            val clientAddress = session.remoteIpAddress ?: "127.0.0.1"

            // Health check endpoint
            if (uri == "/health" || uri == "/health/") {
                return newFixedLengthResponse(Response.Status.OK, "application/json", "{\"status\":\"OK\",\"server\":\"WebsiteServer\"}")
            }

            if (uri.endsWith("/")) {
                uri += "index.html"
            }

            val targetFile = File(rootDir, uri.removePrefix("/"))

            // Strict Directory Traversal Protection
            if (!targetFile.canonicalPath.startsWith(rootDir.canonicalPath)) {
                logRequest(clientAddress, method.name, uri, 403, 0, System.currentTimeMillis() - startTime)
                return newFixedLengthResponse(Response.Status.FORBIDDEN, MIME_PLAINTEXT, "403 Forbidden")
            }

            if (!targetFile.exists() || !targetFile.isFile) {
                // Try index.html fallback for root
                val indexFallback = File(targetFile, "index.html")
                if (indexFallback.exists() && indexFallback.canonicalPath.startsWith(rootDir.canonicalPath)) {
                    return serveFile(indexFallback, uri, clientAddress, method.name, startTime)
                }
                logRequest(clientAddress, method.name, uri, 404, 0, System.currentTimeMillis() - startTime)
                return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "404 Not Found")
            }

            return serveFile(targetFile, uri, clientAddress, method.name, startTime)
        }

        private fun serveFile(file: File, uri: String, client: String, method: String, startTime: Long): Response {
            val mimeType = getMimeType(file.name)
            val inputStream = FileInputStream(file)
            val response = newFixedLengthResponse(Response.Status.OK, mimeType, inputStream, file.length())
            response.addHeader("Content-Length", file.length().toString())

            logRequest(client, method, uri, 200, file.length(), System.currentTimeMillis() - startTime)
            return response
        }

        private fun logRequest(client: String, method: String, path: String, code: Int, size: Long, duration: Long) {
            scope.launch {
                accessLogDao.insert(
                    AccessLogEntity(
                        clientAddress = client,
                        requestMethod = method,
                        requestPath = path,
                        responseCode = code,
                        responseSize = size,
                        responseDuration = duration,
                        serverType = "WEBSITE"
                    )
                )
            }
        }

        private fun getMimeType(filename: String): String {
            val ext = filename.substringAfterLast('.', "").lowercase()
            return when (ext) {
                "html", "htm" -> "text/html"
                "css" -> "text/css"
                "js" -> "application/javascript"
                "json" -> "application/json"
                "svg" -> "image/svg+xml"
                "png" -> "image/png"
                "jpg", "jpeg" -> "image/jpeg"
                "webp" -> "image/webp"
                "gif" -> "image/gif"
                "woff", "woff2" -> "font/woff2"
                "ttf" -> "font/ttf"
                else -> "application/octet-stream"
            }
        }
    }
}
