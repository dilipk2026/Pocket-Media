package com.pocketmedia.app.di

import android.content.Context
import androidx.room.Room
import com.pocketmedia.app.database.PocketMediaDatabase
import com.pocketmedia.app.database.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PocketMediaDatabase {
        return Room.databaseBuilder(
            context,
            PocketMediaDatabase::class.java,
            "pocket_media.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideServerDao(db: PocketMediaDatabase): ServerDao = db.serverDao()

    @Provides
    fun provideWebsiteDao(db: PocketMediaDatabase): WebsiteDao = db.websiteDao()

    @Provides
    fun provideMediaFolderDao(db: PocketMediaDatabase): MediaFolderDao = db.mediaFolderDao()

    @Provides
    fun provideMediaFileDao(db: PocketMediaDatabase): MediaFileDao = db.mediaFileDao()

    @Provides
    fun provideTunnelDao(db: PocketMediaDatabase): TunnelDao = db.tunnelDao()

    @Provides
    fun provideAccessLogDao(db: PocketMediaDatabase): AccessLogDao = db.accessLogDao()

    @Provides
    fun provideAppSettingsDao(db: PocketMediaDatabase): AppSettingsDao = db.appSettingsDao()
}
