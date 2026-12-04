package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.datastore.PocketMediaPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val mediaPort: Int = 8080,
    val websitePort: Int = 8081,
    val proxyPort: Int = 8787,
    val enableAuth: Boolean = false,
    val authPassword: String = "",
    val autoStart: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application,
    private val prefs: PocketMediaPreferences
) : AndroidViewModel(application) {

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(prefs.mediaPort, prefs.websitePort, prefs.proxyPort, ::Triple),
        combine(prefs.enableAuth, prefs.authPassword, prefs.autoStart, ::Triple)
    ) { ports, security ->
        SettingsUiState(
            mediaPort = ports.first,
            websitePort = ports.second,
            proxyPort = ports.third,
            enableAuth = security.first,
            authPassword = security.second,
            autoStart = security.third
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun updateMediaPort(port: Int) {
        viewModelScope.launch { prefs.updateMediaPort(port) }
    }

    fun updateWebsitePort(port: Int) {
        viewModelScope.launch { prefs.updateWebsitePort(port) }
    }

    fun updateProxyPort(port: Int) {
        viewModelScope.launch { prefs.updateProxyPort(port) }
    }

    fun updateAuthSettings(enabled: Boolean, password: String) {
        viewModelScope.launch { prefs.updateAuthSettings(enabled, password) }
    }

    fun updateAutoStart(autoStart: Boolean) {
        viewModelScope.launch { prefs.updateAutoStart(autoStart) }
    }
}
