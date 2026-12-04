package com.pocketmedia.app.database.dao

import androidx.room.*
import com.pocketmedia.app.database.entity.WebsiteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WebsiteDao {
    @Query("SELECT * FROM websites ORDER BY createdAt DESC")
    fun getAllWebsites(): Flow<List<WebsiteEntity>>

    @Query("SELECT * FROM websites WHERE enabled = 1")
    suspend fun getEnabledWebsites(): List<WebsiteEntity>

    @Query("SELECT * FROM websites WHERE id = :id LIMIT 1")
    suspend fun getWebsiteById(id: Long): WebsiteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(website: WebsiteEntity): Long

    @Delete
    suspend fun delete(website: WebsiteEntity)

    @Query("DELETE FROM websites WHERE id = :id")
    suspend fun deleteById(id: Long)
}
