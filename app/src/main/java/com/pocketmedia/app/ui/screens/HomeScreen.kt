package com.pocketmedia.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pocketmedia.app.ui.theme.PocketMediaTheme
import com.pocketmedia.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToPublicHost: () -> Unit = {},
    onNavigateToMediaHub: () -> Unit = {},
    onNavigateToWebsiteHub: () -> Unit = {},
    onNavigateToDiagnostics: () -> Unit = {},
    onNavigateToLogs: () -> Unit = {},
    onNavigateToStorage: () -> Unit = {},
    onNavigateToPermissions: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PocketMedia Dashboard", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = onNavigateToPermissions) {
                        Icon(Icons.Default.Security, contentDescription = "Permission Manager")
                    }
                    IconButton(onClick = onNavigateToLogs) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Access Logs")
                    }
                    IconButton(onClick = { viewModel.updateNetworkAndStorageInfo() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Status")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Permission Grant Card if missing
            if (!uiState.hasAllFilesPermission) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Spacer(Modifier.width(8.dp))
                            Text("All Files Storage Permission Required", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                        Text(
                            "Grant 'All Files Access' permission so PocketMedia can index and host media/website files directly from your storage.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { viewModel.requestAllFilesPermission() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                            ) {
                                Icon(Icons.Default.Security, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Grant Access")
                            }
                            OutlinedButton(onClick = onNavigateToPermissions) {
                                Text("Manage All")
                            }
                        }
                    }
                }
            }

            // Quick Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.startAllServices() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Start All")
                }
                OutlinedButton(
                    onClick = { viewModel.stopAllServices() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Stop All")
                }
            }

            // 1-Tap Diagnose Card
            ElevatedCard(
                onClick = onNavigateToDiagnostics,
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Dns, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Run Network & Server Diagnostics", style = MaterialTheme.typography.titleMedium)
                            Text("Test 127.0.0.1 proxy, LAN IP & Public Tunnel", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }

            // Server Status Grid
            Text("Service Status", style = MaterialTheme.typography.titleMedium)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatusCard(
                    title = "Media Server",
                    subtitle = "Port 8080",
                    state = uiState.mediaServerState,
                    icon = Icons.Default.PlayCircle,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToMediaHub
                )
                StatusCard(
                    title = "Website Server",
                    subtitle = "Port 8081",
                    state = uiState.websiteServerState,
                    icon = Icons.Default.Web,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToWebsiteHub
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatusCard(
                    title = "Reverse Proxy",
                    subtitle = "127.0.0.1:8787",
                    state = uiState.proxyServerState,
                    icon = Icons.Default.Router,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToDiagnostics
                )
                StatusCard(
                    title = "PublicHost",
                    subtitle = if (uiState.publicUrl.isNotEmpty()) uiState.publicUrl else "TryCloudflare",
                    state = uiState.publicHostState,
                    icon = Icons.Default.Cloud,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToPublicHost
                )
            }

            // Network & Diagnostics Card
            ElevatedCard(onClick = onNavigateToDiagnostics, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Network Information", style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("LAN IP Address:")
                        Text(uiState.lanIp, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (uiState.publicUrl.isNotEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Public Tunnel:")
                            Text(uiState.publicUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Storage Metrics Card
            ElevatedCard(onClick = onNavigateToStorage, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Storage Metrics", style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                    LinearProgressIndicator(
                        progress = { uiState.storageUsagePercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Storage Used: ${uiState.storageUsagePercent}%")
                        Text("Available: ${uiState.storageAvailableGb} GB")
                    }
                }
            }
        }
    }
}

@Composable
fun StatusCard(
    title: String,
    subtitle: String,
    state: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val badgeColor = when (state.uppercase()) {
        "RUNNING", "CONNECTED" -> MaterialTheme.colorScheme.primary
        "STARTING", "RECONNECTING" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline
    }

    Card(onClick = onClick, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = badgeColor)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
            AssistChip(
                onClick = {},
                label = { Text(state, style = MaterialTheme.typography.labelSmall) },
                colors = AssistChipDefaults.assistChipColors(containerColor = badgeColor.copy(alpha = 0.2f))
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    PocketMediaTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("PocketMedia Dashboard", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusCard("Media Server", "Port 8080", "RUNNING", Icons.Default.PlayCircle, Modifier.weight(1f))
                    StatusCard("Website Server", "Port 8081", "RUNNING", Icons.Default.Web, Modifier.weight(1f))
                }
            }
        }
    }
}
