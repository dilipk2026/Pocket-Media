package com.pocketmedia.app.publichost

import android.content.Context
import com.pocketmedia.app.database.dao.TunnelDao
import com.pocketmedia.app.database.entity.TunnelEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudflaredNativeController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tunnelDao: TunnelDao
) {
    private var process: Process? = null
    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)
    private val urlPattern = Pattern.compile("https://[a-zA-Z0-9-]+\\.trycloudflare\\.com")

    @Synchronized
    fun startQuickTunnel(targetUrl: String = "http://127.0.0.1:8787") {
        stopQuickTunnel()

        job = scope.launch {
            val tunnelRecord = TunnelEntity(
                provider = "Cloudflare",
                tunnelType = "QuickTunnel",
                connectionState = "CONNECTING",
                startedAt = System.currentTimeMillis()
            )
            val tunnelId = tunnelDao.insertOrUpdate(tunnelRecord)

            try {
                val binaryFile = getOrExtractCloudflaredBinary()
                if (binaryFile == null || !binaryFile.exists()) {
                    tunnelDao.updateState(
                        tunnelId,
                        "FAILED",
                        "Native 'cloudflared' ARM64 Bionic binary not found. Standard Linux binaries are incompatible with Android Bionic libc. Packaged static GOOS=android binary in lib/arm64-v8a/libcloudflared.so required."
                    )
                    return@launch
                }

                val pb = ProcessBuilder(
                    binaryFile.absolutePath,
                    "tunnel",
                    "--no-autoupdate",
                    "--url", targetUrl
                )
                pb.redirectErrorStream(true)
                val proc = pb.start()
                process = proc

                val reader = BufferedReader(InputStreamReader(proc.inputStream))
                var line: String? = reader.readLine()
                var foundUrl = false

                while (line != null) {
                    val matcher = urlPattern.matcher(line)
                    if (matcher.find()) {
                        val discoveredUrl = matcher.group()
                        foundUrl = true
                        tunnelDao.insertOrUpdate(
                            tunnelRecord.copy(
                                id = tunnelId,
                                connectionState = "CONNECTED",
                                publicUrl = discoveredUrl,
                                lastConnectedAt = System.currentTimeMillis()
                            )
                        )
                    }
                    line = reader.readLine()
                }

                val exitCode = proc.waitFor()
                if (!foundUrl) {
                    tunnelDao.updateState(tunnelId, "FAILED", "Process exited with code $exitCode. Ensure 127.0.0.1:8787 local proxy is running.")
                }
            } catch (e: Exception) {
                tunnelDao.updateState(tunnelId, "FAILED", e.localizedMessage ?: "Process execution failed")
            }
        }
    }

    @Synchronized
    fun stopQuickTunnel() {
        job?.cancel()
        job = null
        process?.destroy()
        process = null

        scope.launch {
            val current = tunnelDao.getActiveTunnelDirect()
            if (current != null) {
                tunnelDao.updateState(current.id, "DISCONNECTED", null)
            }
        }
    }

    private fun getOrExtractCloudflaredBinary(): File? {
        // 1. Check native library directory (SELinux allows execution from nativeLibraryDir)
        val nativeLib = File(context.applicationInfo.nativeLibraryDir, "libcloudflared.so")
        if (nativeLib.exists() && nativeLib.canExecute()) {
            return nativeLib
        }

        // 2. Check files Dir
        val binDir = File(context.filesDir, "bin")
        if (!binDir.exists()) binDir.mkdirs()
        val binaryFile = File(binDir, "cloudflared")

        if (binaryFile.exists() && binaryFile.canExecute()) {
            return binaryFile
        }

        return try {
            context.assets.open("cloudflared").use { input ->
                binaryFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            binaryFile.setExecutable(true, false)
            binaryFile
        } catch (_: Exception) {
            null
        }
    }
}
