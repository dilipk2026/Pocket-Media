package com.pocketmedia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.pocketmedia.app.ui.navigation.PocketMediaComposeApp
import com.pocketmedia.app.ui.theme.PocketMediaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ComposeMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PocketMediaTheme {
                PocketMediaComposeApp()
            }
        }
    }
}
