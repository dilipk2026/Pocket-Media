package com.pocketmedia.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pocketmedia.app.ui.viewmodel.WebsitesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebsitesScreen(
    onNavigateToPreview: (String, String) -> Unit = { _, _ -> },
    viewModel: WebsitesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var websiteName by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    val zipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val name = if (websiteName.isNotBlank()) websiteName else "Site_${System.currentTimeMillis()}"
            viewModel.addWebsite(name, "Imported static ZIP website", it)
            websiteName = ""
            showDialog = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Website Projects") },
                actions = {
                    IconButton(onClick = { showDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Website")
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
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Import Static Website") },
                    text = {
                        OutlinedTextField(
                            value = websiteName,
                            onValueChange = { websiteName = it },
                            label = { Text("Website Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        Button(onClick = { zipPicker.launch("application/zip") }) {
                            Text("Pick ZIP / Folder")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                    }
                )
            }

            if (uiState.websites.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.WebAsset, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(Modifier.height(16.dp))
                        Text("No static website projects hosted.", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { showDialog = true }) {
                            Icon(Icons.Default.FileUpload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Import Website ZIP")
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.websites) { website ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(website.websiteName, style = MaterialTheme.typography.titleMedium)
                                    Switch(
                                        checked = website.enabled,
                                        onCheckedChange = { viewModel.toggleWebsite(website) }
                                    )
                                }
                                Text("Entry file: ${website.entryFile}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val url = "http://127.0.0.1:8787/website/"
                                            onNavigateToPreview(url, website.websiteName)
                                        }
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Live Preview")
                                    }

                                    OutlinedButton(onClick = { viewModel.deleteWebsite(website) }) {
                                        Icon(Icons.Default.Delete, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
