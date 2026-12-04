package com.pocketmedia.app.server.mediaserver

import android.content.Context
import androidx.documentfile.provider.DocumentFile
import com.pocketmedia.app.database.dao.AccessLogDao
import com.pocketmedia.app.database.entity.AccessLogEntity
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaServerEngine @Inject constructor(
    private val accessLogDao: AccessLogDao
) {
    private var server: EmbeddedMediaServer? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    @Synchronized
    fun startServer(port: Int = 8080, context: Context, fileProvider: (String) -> DocumentFile?) {
        stopServer()
        server = EmbeddedMediaServer(port, context, fileProvider, accessLogDao, scope).apply {
            start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
        }
    }

    @Synchronized
    fun stopServer() {
        server?.stop()
        server = null
    }

    fun isRunning(): Boolean = server?.isAlive == true

    private class EmbeddedMediaServer(
        port: Int,
        private val context: Context,
        private val fileProvider: (String) -> DocumentFile?,
        private val accessLogDao: AccessLogDao,
        private val scope: CoroutineScope
    ) : NanoHTTPD("0.0.0.0", port) {

        private object RangeNotSatisfiableStatus : Response.IStatus {
            override fun getRequestStatus(): Int = 416
            override fun getDescription(): String = "Range Not Satisfiable"
        }

        override fun serve(session: IHTTPSession): Response {
            val startTime = System.currentTimeMillis()
            val uri = session.uri
            val method = session.method
            val clientAddress = session.remoteIpAddress ?: "127.0.0.1"

            // Health check endpoint
            if (uri == "/health" || uri == "/health/") {
                return newFixedLengthResponse(Response.Status.OK, "application/json", "{\"status\":\"OK\",\"server\":\"MediaServer\"}")
            }

            val docFile = fileProvider(uri)
            if (docFile == null || !docFile.exists() || !docFile.isFile) {
                logRequest(clientAddress, method.name, uri, 404, 0, System.currentTimeMillis() - startTime)
                return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "File Not Found")
            }

            val fileLength = docFile.length()
            val mimeType = docFile.type ?: getMimeTypeFromFilename(docFile.name ?: "")
            val rangeHeader = session.headers["range"]

            var response: Response
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                val ranges = rangeHeader.substring(6).split("-")
                val start = ranges[0].toLongOrNull() ?: 0L
                val end = if (ranges.size > 1 && ranges[1].isNotBlank()) ranges[1].toLong() else fileLength - 1L

                if (start >= fileLength || end >= fileLength || start > end) {
                    response = newFixedLengthResponse(RangeNotSatisfiableStatus, MIME_PLAINTEXT, "")
                    response.addHeader("Content-Range", "bytes */$fileLength")
                } else {
                    val contentLength = end - start + 1
                    val inputStream = context.contentResolver.openInputStream(docFile.uri)
                    inputStream?.skip(start)

                    response = newFixedLengthResponse(Response.Status.PARTIAL_CONTENT, mimeType, inputStream, contentLength)
                    response.addHeader("Content-Range", "bytes $start-$end/$fileLength")
                    response.addHeader("Content-Length", contentLength.toString())
                    response.addHeader("Accept-Ranges", "bytes")
                }
            } else {
                val inputStream = context.contentResolver.openInputStream(docFile.uri)
                response = newFixedLengthResponse(Response.Status.OK, mimeType, inputStream, fileLength)
                response.addHeader("Content-Length", fileLength.toString())
                response.addHeader("Accept-Ranges", "bytes")
            }

            logRequest(clientAddress, method.name, uri, response.status.requestStatus, fileLength, System.currentTimeMillis() - startTime)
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
                        serverType = "MEDIA"
                    )
                )
            }
        }

        private fun getMimeTypeFromFilename(filename: String): String {
            val ext = filename.substringAfterLast('.', "").lowercase()
            return when (ext) {
                "mp4" -> "video/mp4"
                "mkv" -> "video/x-matroska"
                "webm" -> "video/webm"
                "mp3" -> "audio/mpeg"
                "wav" -> "audio/wav"
                "aac" -> "audio/aac"
                "flac" -> "audio/flac"
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "gif" -> "image/gif"
                "webp" -> "image/webp"
                "pdf" -> "application/pdf"
                else -> "application/octet-stream"
            }
        }
    }
}
