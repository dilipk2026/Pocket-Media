package com.pocketmedia.app.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pocketmedia.app.database.dao.*
import com.pocketmedia.app.database.entity.*

@Database(
    entities = [
        ServerEntity::class,
        WebsiteEntity::class,
        MediaFolderEntity::class,
        MediaFileEntity::class,
        TunnelEntity::class,
        AccessLogEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PocketMediaDatabase : RoomDatabase() {
    abstract fun serverDao(): ServerDao
    abstract fun websiteDao(): WebsiteDao
    abstract fun mediaFolderDao(): MediaFolderDao
    abstract fun mediaFileDao(): MediaFileDao
    abstract fun tunnelDao(): TunnelDao
    abstract fun accessLogDao(): AccessLogDao
    abstract fun appSettingsDao(): AppSettingsDao
}
