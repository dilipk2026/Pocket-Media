package com.pocketmedia.app.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pocket_media_prefs")

@Singleton
class PocketMediaPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val MEDIA_PORT = intPreferencesKey("media_port")
        val WEBSITE_PORT = intPreferencesKey("website_port")
        val PROXY_PORT = intPreferencesKey("proxy_port")
        val ENABLE_AUTH = booleanPreferencesKey("enable_auth")
        val AUTH_PASSWORD = stringPreferencesKey("auth_password")
        val AUTO_START = booleanPreferencesKey("auto_start")
    }

    val mediaPort: Flow<Int> = context.dataStore.data.map { prefs -> prefs[MEDIA_PORT] ?: 8080 }
    val websitePort: Flow<Int> = context.dataStore.data.map { prefs -> prefs[WEBSITE_PORT] ?: 8081 }
    val proxyPort: Flow<Int> = context.dataStore.data.map { prefs -> prefs[PROXY_PORT] ?: 8787 }
    val enableAuth: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[ENABLE_AUTH] ?: false }
    val authPassword: Flow<String> = context.dataStore.data.map { prefs -> prefs[AUTH_PASSWORD] ?: "" }
    val autoStart: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[AUTO_START] ?: false }

    suspend fun updateMediaPort(port: Int) {
        context.dataStore.edit { prefs -> prefs[MEDIA_PORT] = port }
    }

    suspend fun updateWebsitePort(port: Int) {
        context.dataStore.edit { prefs -> prefs[WEBSITE_PORT] = port }
    }

    suspend fun updateProxyPort(port: Int) {
        context.dataStore.edit { prefs -> prefs[PROXY_PORT] = port }
    }

    suspend fun updateAuthSettings(enabled: Boolean, password: String) {
        context.dataStore.edit { prefs ->
            prefs[ENABLE_AUTH] = enabled
            prefs[AUTH_PASSWORD] = password
        }
    }

    suspend fun updateAutoStart(autoStart: Boolean) {
        context.dataStore.edit { prefs -> prefs[AUTO_START] = autoStart }
    }
}
