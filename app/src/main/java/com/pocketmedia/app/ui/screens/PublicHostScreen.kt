package com.pocketmedia.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pocketmedia.app.ui.viewmodel.PublicHostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicHostScreen(
    onNavigateToDiagnostics: () -> Unit = {},
    viewModel: PublicHostViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PublicHost - Quick Tunnel") },
                actions = {
                    IconButton(onClick = onNavigateToDiagnostics) {
                        Icon(Icons.Default.Dns, contentDescription = "Run Diagnostics")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Default.CloudQueue,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = when (uiState.connectionState) {
                            "CONNECTED" -> MaterialTheme.colorScheme.primary
                            "FAILED" -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )

                    Text("Cloudflare Quick Tunnel", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Public access without root, Termux, or account setup.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    AssistChip(
                        onClick = {},
                        label = { Text("Status: " + uiState.connectionState) }
                    )

                    if (uiState.publicUrl.isNotEmpty() && uiState.connectionState == "CONNECTED") {
                        OutlinedTextField(
                            value = uiState.publicUrl,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Public URL (Verified)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (!uiState.lastError.isNullOrBlank() && uiState.connectionState == "FAILED") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(8.dp))
                                Text(uiState.lastError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { viewModel.toggleTunnelConnection() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.connectionState == "CONNECTED") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (uiState.connectionState == "CONNECTED") "Disconnect" else "Connect Tunnel")
                        }

                        OutlinedButton(
                            onClick = onNavigateToDiagnostics,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Dns, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Diagnose")
                        }
                    }
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tunnel Limitations & Info", style = MaterialTheme.typography.titleSmall)
                    Text("• TryCloudflare URLs are temporary and reset on reconnect.", style = MaterialTheme.typography.bodySmall)
                    Text("• Suitable for development, testing, and temporary file sharing.", style = MaterialTheme.typography.bodySmall)
                    Text("• Local hosting remains active on LAN even if PublicHost fails.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
