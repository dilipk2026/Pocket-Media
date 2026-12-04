package com.pocketmedia.app.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tunnels")
data class TunnelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val provider: String = "Cloudflare",
    val tunnelType: String = "QuickTunnel",
    val publicUrl: String = "",
    val connectionState: String = "DISCONNECTED",
    val startedAt: Long = 0,
    val lastConnectedAt: Long = 0,
    val lastError: String? = null
)
