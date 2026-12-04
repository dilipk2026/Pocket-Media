package com.pocketmedia.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PocketMediaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
