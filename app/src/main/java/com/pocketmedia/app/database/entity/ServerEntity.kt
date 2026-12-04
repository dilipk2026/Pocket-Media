package com.pocketmedia.app.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val serverName: String,
    val serverType: String,
    val port: Int,
    val bindAddress: String = "0.0.0.0",
    val enabled: Boolean = true,
    val runningState: String = "STOPPED",
    val autoStart: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
