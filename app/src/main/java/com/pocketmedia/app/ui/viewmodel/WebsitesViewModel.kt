package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.database.dao.WebsiteDao
import com.pocketmedia.app.database.entity.WebsiteEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WebsitesUiState(
    val websites: List<WebsiteEntity> = emptyList(),
    val isImporting: Boolean = false,
    val importMessage: String? = null
)

@HiltViewModel
class WebsitesViewModel @Inject constructor(
    application: Application,
    private val websiteDao: WebsiteDao
) : AndroidViewModel(application) {

    val uiState: StateFlow<WebsitesUiState> = websiteDao.getAllWebsites().map { websites ->
        WebsitesUiState(websites = websites)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WebsitesUiState())

    fun addWebsite(name: String, description: String, folderUri: Uri, entryFile: String = "index.html") {
        viewModelScope.launch {
            val website = WebsiteEntity(
                websiteName = name,
                description = description,
                folderUri = folderUri.toString(),
                entryFile = entryFile,
                enabled = true
            )
            websiteDao.insertOrUpdate(website)
        }
    }

    fun toggleWebsite(website: WebsiteEntity) {
        viewModelScope.launch {
            val updated = website.copy(enabled = !website.enabled, updatedAt = System.currentTimeMillis())
            websiteDao.insertOrUpdate(updated)
        }
    }

    fun deleteWebsite(website: WebsiteEntity) {
        viewModelScope.launch {
            websiteDao.delete(website)
        }
    }
}
