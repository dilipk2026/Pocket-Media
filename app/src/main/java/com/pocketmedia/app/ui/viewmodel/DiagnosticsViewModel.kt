package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.database.dao.TunnelDao
import com.pocketmedia.app.network.NetworkDiagnosticReport
import com.pocketmedia.app.network.NetworkDiagnosticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiagnosticsViewModel @Inject constructor(
    application: Application,
    private val diagnosticsManager: NetworkDiagnosticsManager,
    private val tunnelDao: TunnelDao
) : AndroidViewModel(application) {

    private val _report = MutableStateFlow<NetworkDiagnosticReport?>(null)
    val report: StateFlow<NetworkDiagnosticReport?> = _report.asStateFlow()

    init {
        runDiagnostics()
    }

    fun runDiagnostics() {
        viewModelScope.launch {
            val tunnel = tunnelDao.getActiveTunnelDirect()
            val publicUrl = if (tunnel?.connectionState == "CONNECTED") tunnel.publicUrl else ""
            _report.value = diagnosticsManager.runDiagnostics(8787, publicUrl)
        }
    }
}
