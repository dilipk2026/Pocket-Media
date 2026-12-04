package com.pocketmedia.app.database.dao

import androidx.room.*
import com.pocketmedia.app.database.entity.MediaFolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaFolderDao {
    @Query("SELECT * FROM media_folders ORDER BY folderName ASC")
    fun getAllFolders(): Flow<List<MediaFolderEntity>>

    @Query("SELECT * FROM media_folders WHERE enabled = 1")
    suspend fun getEnabledFolders(): List<MediaFolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(folder: MediaFolderEntity): Long

    @Delete
    suspend fun delete(folder: MediaFolderEntity)
}
