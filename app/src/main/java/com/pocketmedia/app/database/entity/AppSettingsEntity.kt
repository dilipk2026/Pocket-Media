package com.pocketmedia.app.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Long = 1,
    val mediaPort: Int = 8080,
    val websitePort: Int = 8081,
    val proxyPort: Int = 8787,
    val enableAuth: Boolean = false,
    val autoStartServices: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
