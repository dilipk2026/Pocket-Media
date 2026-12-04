package com.pocketmedia.app.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pocketmedia.app.security.PermissionManager
import com.pocketmedia.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionManagerScreen(
    onNavigateBack: () -> Unit = {},
    permissionManager: PermissionManager? = null
) {
    val context = LocalContext.current
    var hasAllFilesAccess by remember { mutableStateOf(false) }
    var hasMediaAccess by remember { mutableStateOf(false) }
    var isIgnoringBatteryOpt by remember { mutableStateOf(false) }

    fun checkPermissions() {
        hasAllFilesAccess = permissionManager?.hasAllFilesPermission() ?: (
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) android.os.Environment.isExternalStorageManager() else true
        )
        hasMediaAccess = permissionManager?.hasMediaPermissions() ?: true
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        isIgnoringBatteryOpt = powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    }

    LaunchedEffect(Unit) {
        checkPermissions()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permission Manager") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { checkPermissions() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recheck Permissions")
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
            // Category A: All Files & Storage Access
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("A. Storage & File Access", style = MaterialTheme.typography.titleMedium)
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text(if (hasAllFilesAccess) "GRANTED" else "DENIED") },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (hasAllFilesAccess) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                            )
                        )
                    }
                    Text(
                        "All Files Access (MANAGE_EXTERNAL_STORAGE) allows PocketMedia to index media files and host static website folders directly from your internal or SD card storage.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            permissionManager?.openAllFilesPermissionSettings() ?: run {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                context.startActivity(intent)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (hasAllFilesAccess) "Manage Storage Permissions" else "Grant Storage Access")
                    }
                }
            }

            // Category B: Notifications & Background Service
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("B. Foreground Notifications", style = MaterialTheme.typography.titleMedium)
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text("REQUIRED") }
                        )
                    }
                    Text(
                        "POST_NOTIFICATIONS provides a persistent status notification while the hosting server runs in the background.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Category C: Battery Optimization
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BatteryFull, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("C. Battery Optimization", style = MaterialTheme.typography.titleMedium)
                        }
                        AssistChip(
                            onClick = {},
                            label = { Text(if (isIgnoringBatteryOpt) "OPTIMIZED" else "RESTRICTED") }
                        )
                    }
                    Text(
                        "Disabling battery optimization prevents Android from terminating the local HTTP server when the screen turns off.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                context.startActivity(intent)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.BatterySaver, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Configure Battery Optimization")
                    }
                }
            }

            // Quick Actions Card
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Permission Dashboard Actions", style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { checkPermissions() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Recheck All")
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("App Settings")
                        }
                    }
                }
            }
        }
    }
}
