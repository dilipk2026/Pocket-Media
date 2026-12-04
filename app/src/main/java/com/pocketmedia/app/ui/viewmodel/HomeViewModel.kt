package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.os.Environment
import android.os.StatFs
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.database.dao.ServerDao
import com.pocketmedia.app.database.dao.TunnelDao
import com.pocketmedia.app.database.entity.ServerEntity
import com.pocketmedia.app.security.PermissionManager
import com.pocketmedia.app.server.PocketMediaHostingService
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
    val lanIp: String = "Offline",
    val publicUrl: String = "",
    val storageUsagePercent: Int = 0,
    val storageAvailableGb: Double = 0.0,
    val hasAllFilesPermission: Boolean = true,
    val activeRequests: Int = 0,
    val uptimeSeconds: Long = 0,
    val isStartingAll: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val serverDao: ServerDao,
    private val tunnelDao: TunnelDao,
    private val permissionManager: PermissionManager
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeServers()
        observeTunnel()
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
            _uiState.update { it.copy(isStartingAll = true) }
            val now = System.currentTimeMillis()
            serverDao.insertOrUpdate(ServerEntity(serverName = "Media Server", serverType = "MEDIA", port = 8080, runningState = "RUNNING", updatedAt = now))
            serverDao.insertOrUpdate(ServerEntity(serverName = "Website Server", serverType = "WEBSITE", port = 8081, runningState = "RUNNING", updatedAt = now))
            serverDao.insertOrUpdate(ServerEntity(serverName = "Reverse Proxy", serverType = "PROXY", port = 8787, runningState = "RUNNING", updatedAt = now))

            val context = getApplication<Application>().applicationContext
            val intent = Intent(context, PocketMediaHostingService::class.java).apply {
                action = PocketMediaHostingService.ACTION_START_ALL
            }
            ContextCompat.startForegroundService(context, intent)
            _uiState.update { it.copy(isStartingAll = false) }
        }
    }

    fun stopAllServices() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            serverDao.updateRunningState("MEDIA", "STOPPED", now)
            serverDao.updateRunningState("WEBSITE", "STOPPED", now)
            serverDao.updateRunningState("PROXY", "STOPPED", now)

            val context = getApplication<Application>().applicationContext
            val intent = Intent(context, PocketMediaHostingService::class.java).apply {
                action = PocketMediaHostingService.ACTION_STOP_ALL
            }
            context.startService(intent)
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
