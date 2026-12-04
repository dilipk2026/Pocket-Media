package com.pocketmedia.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pocketmedia.app.database.entity.MediaFileEntity
import com.pocketmedia.app.ui.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaScreen(
    viewModel: MediaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFileForPreview by remember { mutableStateOf<MediaFileEntity?>(null) }

    val safFolderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.addFolderUri(it, it.lastPathSegment ?: "Media Folder")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Media Hosting Library") },
                actions = {
                    IconButton(onClick = { safFolderPicker.launch(null) }) {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = "Add Storage Folder")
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
            // Search & Filter Row
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                label = { Text("Search media files...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            // Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "VIDEO", "AUDIO", "IMAGE", "DOCUMENT").forEach { filter ->
                    FilterChip(
                        selected = uiState.selectedFilter == filter,
                        onClick = { viewModel.updateFilter(filter) },
                        label = { Text(filter) }
                    )
                }
            }

            // Media Files List
            if (uiState.files.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PermMedia, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(Modifier.height(16.dp))
                        Text("No media files found.", style = MaterialTheme.typography.bodyLarge)
                        Text("Tap + icon to add a storage folder SAF URI.", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { safFolderPicker.launch(null) }) {
                            Text("Select Media Folder")
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.files) { file ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFileForPreview = file }
                        ) {
                            ListItem(
                                headlineContent = { Text(file.displayName) },
                                supportingContent = { Text("${file.mimeType} • ${file.fileSize / (1024 * 1024)} MB") },
                                leadingContent = {
                                    val icon = when (file.mediaType.uppercase()) {
                                        "VIDEO" -> Icons.Default.Movie
                                        "AUDIO" -> Icons.Default.MusicNote
                                        "IMAGE" -> Icons.Default.Image
                                        else -> Icons.Default.InsertDriveFile
                                    }
                                    Icon(icon, contentDescription = null)
                                },
                                trailingContent = {
                                    IconButton(onClick = { selectedFileForPreview = file }) {
                                        Icon(Icons.Default.PlayCircle, contentDescription = "Live Preview Stream")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Media Preview Stream Dialog
            selectedFileForPreview?.let { file ->
                AlertDialog(
                    onDismissRequest = { selectedFileForPreview = null },
                    title = { Text("Live Preview: ${file.displayName}") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Media Type: ${file.mediaType}")
                            Text("MIME: ${file.mimeType}")
                            Text("Local Stream Endpoint:")
                            SelectionContainer {
                                Text("http://127.0.0.1:8787/media/${file.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { selectedFileForPreview = null }) {
                            Text("Close")
                        }
                    }
                )
            }
        }
    }
}
