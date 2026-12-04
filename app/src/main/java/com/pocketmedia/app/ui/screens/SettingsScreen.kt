package com.pocketmedia.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pocketmedia.app.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateToDiagnostics: () -> Unit = {},
    onNavigateToLogs: () -> Unit = {},
    onNavigateToSecurity: () -> Unit = {},
    onNavigateToStorage: () -> Unit = {},
    onNavigateToAppInfo: () -> Unit = {},
    onNavigateToHelp: () -> Unit = {},
    onNavigateToPermissions: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    var mediaPortInput by remember(uiState.mediaPort) { mutableStateOf(uiState.mediaPort.toString()) }
    var websitePortInput by remember(uiState.websitePort) { mutableStateOf(uiState.websitePort.toString()) }
    var proxyPortInput by remember(uiState.proxyPort) { mutableStateOf(uiState.proxyPort.toString()) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings & Management") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Server Port Configuration", style = MaterialTheme.typography.titleMedium)
                    
                    OutlinedTextField(
                        value = mediaPortInput,
                        onValueChange = {
                            mediaPortInput = it
                            it.toIntOrNull()?.let { p -> viewModel.updateMediaPort(p) }
                        },
                        label = { Text("Media Server Port") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = websitePortInput,
                        onValueChange = {
                            websitePortInput = it
                            it.toIntOrNull()?.let { p -> viewModel.updateWebsitePort(p) }
                        },
                        label = { Text("Website Server Port") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = proxyPortInput,
                        onValueChange = {
                            proxyPortInput = it
                            it.toIntOrNull()?.let { p -> viewModel.updateProxyPort(p) }
                        },
                        label = { Text("Reverse Proxy Port") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Security & Automation", style = MaterialTheme.typography.titleMedium)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Require Password Auth")
                        Switch(
                            checked = uiState.enableAuth,
                            onCheckedChange = { viewModel.updateAuthSettings(it, uiState.authPassword) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto Start Services on Boot")
                        Switch(
                            checked = uiState.autoStart,
                            onCheckedChange = { viewModel.updateAutoStart(it) }
                        )
                    }
                }
            }

            // Additional Destinations Menu Card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    ListItem(
                        headlineContent = { Text("Permission Manager") },
                        leadingContent = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToPermissions() }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Network Diagnostics") },
                        leadingContent = { Icon(Icons.Default.Dns, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToDiagnostics() }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Access & Server Logs") },
                        leadingContent = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToLogs() }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Security Manager") },
                        leadingContent = { Icon(Icons.Default.Security, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToSecurity() }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Storage Manager") },
                        leadingContent = { Icon(Icons.Default.SdStorage, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToStorage() }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("App Information") },
                        leadingContent = { Icon(Icons.Default.Info, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToAppInfo() }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Help & Troubleshooting") },
                        leadingContent = { Icon(Icons.AutoMirrored.Filled.Help, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToHelp() }
                    )
                }
            }
        }
    }
}
