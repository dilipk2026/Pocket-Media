package com.pocketmedia.app.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val securePrefs = try {
        EncryptedSharedPreferences.create(
            "pocketmedia_secure_secrets",
            masterKeyAlias,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.values()[0],
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (_: Exception) {
        context.getSharedPreferences("pocketmedia_secure_secrets", Context.MODE_PRIVATE)
    }

    fun saveAdminPassword(password: String) {
        val hash = hashPassword(password)
        securePrefs.edit().putString("admin_password_hash", hash).apply()
    }

    fun verifyAdminPassword(password: String): Boolean {
        val storedHash = securePrefs.getString("admin_password_hash", null) ?: return true
        return storedHash == hashPassword(password)
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
