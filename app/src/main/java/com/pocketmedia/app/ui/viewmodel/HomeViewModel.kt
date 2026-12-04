package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.database.dao.ServerDao
import com.pocketmedia.app.database.dao.TunnelDao
import com.pocketmedia.app.security.PermissionManager
import com.pocketmedia.app.server.HostingManager
import com.pocketmedia.app.server.HostingState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.Inet4Address
import java.net.NetworkInterface
import javax.inject.Inject

data class HomeUiState(
    val mediaServerState: String = "STOPPED",
    val websiteServerState: String = "STOPPED",
    val proxyServerState: String = "STOPPED",
    val publicHostState: String = "DISCONNECTED",
    val hostingState: HostingState = HostingState.STOPPED,
    val errorMessage: String? = null,
    val lanIp: String = "Offline",
    val publicUrl: String = "",
    val storageUsagePercent: Int = 0,
    val storageAvailableGb: Double = 0.0,
    val hasAllFilesPermission: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val serverDao: ServerDao,
    private val tunnelDao: TunnelDao,
    private val permissionManager: PermissionManager,
    private val hostingManager: HostingManager
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeServers()
        observeTunnel()
        observeHostingManager()
        updateNetworkAndStorageInfo()
    }

    private fun observeServers() {
        viewModelScope.launch {
            serverDao.getAllServers().collect { servers ->
                val mediaState = servers.find { it.serverType == "MEDIA" }?.runningState ?: "STOPPED"
                val webState = servers.find { it.serverType == "WEBSITE" }?.runningState ?: "STOPPED"
                val proxyState = servers.find { it.serverType == "PROXY" }?.runningState ?: "STOPPED"
                _uiState.update {
                    it.copy(
                        mediaServerState = mediaState,
                        websiteServerState = webState,
                        proxyServerState = proxyState
                    )
                }
            }
        }
    }

    private fun observeTunnel() {
        viewModelScope.launch {
            tunnelDao.getActiveTunnel().collect { tunnels ->
                val tunnel = tunnels.firstOrNull()
                _uiState.update {
                    it.copy(
                        publicHostState = tunnel?.connectionState ?: "DISCONNECTED",
                        publicUrl = tunnel?.publicUrl ?: ""
                    )
                }
            }
        }
    }

    private fun observeHostingManager() {
        viewModelScope.launch {
            combine(hostingManager.hostingState, hostingManager.errorMessage, ::Pair).collect { (state, err) ->
                _uiState.update {
                    it.copy(
                        hostingState = state,
                        errorMessage = err
                    )
                }
            }
        }
    }

    fun updateNetworkAndStorageInfo() {
        viewModelScope.launch {
            val ip = getLocalIpAddress()
            val (usagePercent, availableGb) = getStorageInfo()
            val hasPermission = permissionManager.hasAllFilesPermission()
            _uiState.update {
                it.copy(
                    lanIp = ip,
                    storageUsagePercent = usagePercent,
                    storageAvailableGb = availableGb,
                    hasAllFilesPermission = hasPermission
                )
            }
        }
    }

    fun requestAllFilesPermission() {
        permissionManager.openAllFilesPermissionSettings()
    }

    fun startAllServices() {
        viewModelScope.launch {
            hostingManager.startAll(8080, 8081, 8787)
        }
    }

    fun stopAllServices() {
        viewModelScope.launch {
            hostingManager.stopAll()
        }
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
                        val hostAddress = address.hostAddress
                        if (hostAddress != null && !hostAddress.startsWith("127.")) {
                            return hostAddress
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        return "127.0.0.1"
    }

    private fun getStorageInfo(): Pair<Int, Double> {
        return try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong

            val totalBytes = totalBlocks * blockSize
            val availableBytes = availableBlocks * blockSize
            val usedBytes = totalBytes - availableBytes

            val percent = if (totalBytes > 0) ((usedBytes.toDouble() / totalBytes.toDouble()) * 100).toInt() else 0
            val availableGb = availableBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)

            Pair(percent, String.format("%.2f", availableGb).toDouble())
        } catch (e: Exception) {
            Pair(0, 0.0)
        }
    }
}
