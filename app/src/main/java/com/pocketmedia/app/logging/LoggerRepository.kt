package com.pocketmedia.app.logging

import com.pocketmedia.app.database.dao.AccessLogDao
import com.pocketmedia.app.database.entity.AccessLogEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoggerRepository @Inject constructor(
    private val accessLogDao: AccessLogDao
) {
    val recentLogs: Flow<List<AccessLogEntity>> = accessLogDao.getRecentLogs()

    suspend fun clearLogs() {
        accessLogDao.clearLogs()
    }
}
