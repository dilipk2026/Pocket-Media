package com.pocketmedia.app.database.dao

import androidx.room.*
import com.pocketmedia.app.database.entity.ServerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerDao {
    @Query("SELECT * FROM servers")
    fun getAllServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE serverType = :serverType LIMIT 1")
    suspend fun getServerByType(serverType: String): ServerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(server: ServerEntity): Long

    @Query("UPDATE servers SET runningState = :state, updatedAt = :updatedAt WHERE serverType = :serverType")
    suspend fun updateRunningState(serverType: String, state: String, updatedAt: Long): Int
}
