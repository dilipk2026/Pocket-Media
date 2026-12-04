package com.pocketmedia.app.database.dao

import androidx.room.*
import com.pocketmedia.app.database.entity.MediaFileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaFileDao {
    @Query("SELECT * FROM media_files ORDER BY modifiedAt DESC")
    fun getAllFiles(): Flow<List<MediaFileEntity>>

    @Query("SELECT * FROM media_files WHERE folderId = :folderId")
    fun getFilesForFolder(folderId: Long): Flow<List<MediaFileEntity>>

    @Query("SELECT * FROM media_files WHERE mediaType = :mediaType ORDER BY modifiedAt DESC")
    fun getFilesByType(mediaType: String): Flow<List<MediaFileEntity>>

    @Query("SELECT * FROM media_files WHERE displayName LIKE '%' || :query || '%'")
    fun searchFiles(query: String): Flow<List<MediaFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(files: List<MediaFileEntity>)

    @Query("DELETE FROM media_files WHERE folderId = :folderId")
    suspend fun deleteFilesForFolder(folderId: Long)
}
