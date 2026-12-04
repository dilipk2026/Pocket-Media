package com.pocketmedia.app.database.dao

import androidx.room.*
import com.pocketmedia.app.database.entity.TunnelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TunnelDao {
    @Query("SELECT * FROM tunnels ORDER BY id DESC LIMIT 1")
    fun getActiveTunnel(): Flow<List<TunnelEntity>>

    @Query("SELECT * FROM tunnels ORDER BY id DESC LIMIT 1")
    suspend fun getActiveTunnelDirect(): TunnelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(tunnel: TunnelEntity): Long

    @Query("UPDATE tunnels SET connectionState = :state, lastError = :error WHERE id = :id")
    suspend fun updateState(id: Long, state: String, error: String?): Int
}
