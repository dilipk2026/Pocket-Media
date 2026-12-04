package com.pocketmedia.app.database.dao

import androidx.room.*
import com.pocketmedia.app.database.entity.AccessLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccessLogDao {
    @Query("SELECT * FROM access_logs ORDER BY timestamp DESC LIMIT 200")
    fun getRecentLogs(): Flow<List<AccessLogEntity>>

    @Insert
    suspend fun insert(log: AccessLogEntity): Long

    @Query("DELETE FROM access_logs")
    suspend fun clearLogs()
}
