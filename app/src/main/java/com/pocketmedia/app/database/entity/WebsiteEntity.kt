package com.pocketmedia.app.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "websites")
data class WebsiteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val websiteName: String,
    val description: String = "",
    val folderUri: String,
    val entryFile: String = "index.html",
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
