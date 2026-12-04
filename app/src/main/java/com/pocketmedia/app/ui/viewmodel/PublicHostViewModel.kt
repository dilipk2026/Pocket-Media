package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.database.dao.TunnelDao
import com.pocketmedia.app.publichost.CloudflareQuickTunnelEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PublicHostUiState(
    val connectionState: String = "DISCONNECTED",
    val publicUrl: String = "",
    val provider: String = "Cloudflare Quick Tunnel",
    val lastError: String? = null,
    val isConnecting: Boolean = false
)

@HiltViewModel
class PublicHostViewModel @Inject constructor(
    application: Application,
    private val tunnelDao: TunnelDao,
    private val quickTunnelEngine: CloudflareQuickTunnelEngine
) : AndroidViewModel(application) {

    val uiState: StateFlow<PublicHostUiState> = tunnelDao.getActiveTunnel().map { tunnels ->
        val tunnel = tunnels.firstOrNull()
        PublicHostUiState(
            connectionState = tunnel?.connectionState ?: "DISCONNECTED",
            publicUrl = tunnel?.publicUrl ?: "",
            provider = tunnel?.provider ?: "Cloudflare Quick Tunnel",
            lastError = tunnel?.lastError
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PublicHostUiState())

    fun toggleTunnelConnection() {
        viewModelScope.launch {
            val current = tunnelDao.getActiveTunnelDirect()
            if (current == null || current.connectionState == "DISCONNECTED" || current.connectionState == "FAILED") {
                quickTunnelEngine.startQuickTunnel("http://127.0.0.1:8787")
            } else {
                quickTunnelEngine.stopQuickTunnel()
            }
        }
    }
}
