package com.pocketmedia.app.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "access_logs",
    indices = [Index(value = ["timestamp"]), Index(value = ["serverType"])]
)
data class AccessLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val clientAddress: String,
    val requestMethod: String,
    val requestPath: String,
    val responseCode: Int,
    val responseSize: Long,
    val responseDuration: Long,
    val serverType: String
)
