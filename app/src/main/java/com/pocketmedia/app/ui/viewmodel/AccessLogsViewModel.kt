package com.pocketmedia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketmedia.app.database.dao.AccessLogDao
import com.pocketmedia.app.database.entity.AccessLogEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccessLogsViewModel @Inject constructor(
    application: Application,
    private val accessLogDao: AccessLogDao
) : AndroidViewModel(application) {

    val logs: StateFlow<List<AccessLogEntity>> = accessLogDao.getRecentLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearLogs() {
        viewModelScope.launch {
            accessLogDao.clearLogs()
        }
    }
}
