package com.pocketmedia.app.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class NetworkDiagnosticReport(
    val lanIp: String,
    val networkType: String,
    val isCgnat: Boolean,
    val isMediaServerRunning: Boolean,
    val isWebsiteServerRunning: Boolean,
    val isProxyReachable: Boolean,
    val isInternetAvailable: Boolean,
    val publicTunnelUrl: String = "",
    val isPublicTunnelReachable: Boolean = false,
    val diagnosticSummary: String = ""
)

@Singleton
class NetworkDiagnosticsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun runDiagnostics(proxyPort: Int = 8787, publicUrl: String = ""): NetworkDiagnosticReport = withContext(Dispatchers.IO) {
        val lanIp = getLocalIpAddress()
        val isCgnat = checkIsCgnat(lanIp)
        val networkType = getNetworkType()

        val isMediaServerRunning = checkPortReachable("http://127.0.0.1:8080/")
        val isWebsiteServerRunning = checkPortReachable("http://127.0.0.1:8081/")
        val isProxyReachable = checkPortReachable("http://127.0.0.1:$proxyPort/")
        val isInternetAvailable = checkPortReachable("https://1.1.1.1")
        val isPublicTunnelReachable = if (publicUrl.isNotBlank()) checkPortReachable(publicUrl) else false

        val summary = buildString {
            if (isProxyReachable) {
                append("• Local Reverse Proxy is ONLINE on http://127.0.0.1:$proxyPort/.\n")
            } else {
                append("• Local Reverse Proxy is OFFLINE. Tap 'Start All' on Dashboard.\n")
            }

            if (lanIp != "127.0.0.1" && lanIp != "Offline") {
                append("• LAN Access available at http://$lanIp:$proxyPort/.\n")
            } else {
                append("• Device is not connected to a Wi-Fi/LAN network.\n")
            }

            if (isCgnat) {
                append("• Cellular Carrier NAT (CGNAT) detected ($lanIp). Direct inbound port forwarding is restricted by mobile carrier.\n")
            }

            if (publicUrl.isNotBlank()) {
                if (isPublicTunnelReachable) {
                    append("• Public Tunnel is ONLINE & Verified at $publicUrl.\n")
                } else {
                    append("• Public Tunnel URL ($publicUrl) failed external reachability check.\n")
                }
            }
        }

        NetworkDiagnosticReport(
            lanIp = lanIp,
            networkType = networkType,
            isCgnat = isCgnat,
            isMediaServerRunning = isMediaServerRunning,
            isWebsiteServerRunning = isWebsiteServerRunning,
            isProxyReachable = isProxyReachable,
            isInternetAvailable = isInternetAvailable,
            publicTunnelUrl = publicUrl,
            isPublicTunnelReachable = isPublicTunnelReachable,
            diagnosticSummary = summary
        )
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is Inet4Address) {
                        val host = address.hostAddress
                        if (host != null && !host.startsWith("127.")) {
                            return host
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        return "127.0.0.1"
    }

    private fun checkIsCgnat(ip: String): Boolean {
        if (!ip.startsWith("100.")) return false
        val parts = ip.split(".")
        if (parts.size < 2) return false
        val secondOctet = parts[1].toIntOrNull() ?: return false
        return secondOctet in 64..127
    }

    private fun getNetworkType(): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return "UNKNOWN"
        val activeNetwork = cm.activeNetwork ?: return "DISCONNECTED"
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return "DISCONNECTED"

        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Other"
        }
    }

    private fun checkPortReachable(urlString: String): Boolean {
        return try {
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            conn.requestMethod = "GET"
            conn.responseCode in 200..399
        } catch (_: Exception) {
            false
        }
    }
}
