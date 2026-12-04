package com.pocketmedia.app.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "media_files",
    foreignKeys = [
        ForeignKey(
            entity = MediaFolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["folderId"]), Index(value = ["mediaType"])]
)
data class MediaFileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val folderId: Long,
    val displayName: String,
    val relativePath: String,
    val mimeType: String,
    val fileSize: Long,
    val modifiedAt: Long,
    val mediaType: String,
    val indexedAt: Long = System.currentTimeMillis()
)
