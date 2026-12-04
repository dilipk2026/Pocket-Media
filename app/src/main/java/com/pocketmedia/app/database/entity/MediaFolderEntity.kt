package com.pocketmedia.app.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_folders")
data class MediaFolderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val folderName: String,
    val folderUri: String,
    val permissionGranted: Boolean = true,
    val recursiveScan: Boolean = true,
    val enabled: Boolean = true,
    val lastScannedAt: Long = 0
)
