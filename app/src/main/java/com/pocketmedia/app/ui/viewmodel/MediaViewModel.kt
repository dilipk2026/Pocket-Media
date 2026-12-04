package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.database.dao.MediaFileDao
import com.pocketmedia.app.database.dao.MediaFolderDao
import com.pocketmedia.app.database.entity.MediaFileEntity
import com.pocketmedia.app.database.entity.MediaFolderEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MediaUiState(
    val folders: List<MediaFolderEntity> = emptyList(),
    val files: List<MediaFileEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "ALL",
    val isScanning: Boolean = false
)

@HiltViewModel
class MediaViewModel @Inject constructor(
    application: Application,
    private val mediaFolderDao: MediaFolderDao,
    private val mediaFileDao: MediaFileDao
) : AndroidViewModel(application) {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("ALL")
    private val _isScanning = MutableStateFlow(false)

    val uiState: StateFlow<MediaUiState> = combine(
        mediaFolderDao.getAllFolders(),
        mediaFileDao.getAllFiles(),
        _searchQuery,
        _selectedFilter,
        _isScanning
    ) { folders, files, query, filter, scanning ->
        val filteredFiles = files.filter { file ->
            val matchesSearch = query.isEmpty() || file.displayName.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                "VIDEO" -> file.mediaType.uppercase() == "VIDEO"
                "AUDIO" -> file.mediaType.uppercase() == "AUDIO"
                "IMAGE" -> file.mediaType.uppercase() == "IMAGE"
                "DOCUMENT" -> file.mediaType.uppercase() == "DOCUMENT"
                else -> true
            }
            matchesSearch && matchesFilter
        }
        MediaUiState(
            folders = folders,
            files = filteredFiles,
            searchQuery = query,
            selectedFilter = filter,
            isScanning = scanning
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MediaUiState())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun addFolderUri(uri: Uri, folderName: String) {
        viewModelScope.launch {
            val folder = MediaFolderEntity(
                folderName = folderName,
                folderUri = uri.toString(),
                permissionGranted = true,
                lastScannedAt = System.currentTimeMillis()
            )
            mediaFolderDao.insertOrUpdate(folder)
        }
    }

    fun deleteFolder(folder: MediaFolderEntity) {
        viewModelScope.launch {
            mediaFolderDao.delete(folder)
            mediaFileDao.deleteFilesForFolder(folder.id)
        }
    }
}
