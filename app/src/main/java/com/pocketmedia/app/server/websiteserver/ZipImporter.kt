package com.pocketmedia.app.server.websiteserver

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ZipImporter @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun importWebsiteZip(zipUri: Uri, websiteName: String): File = withContext(Dispatchers.IO) {
        val baseDir = File(context.filesDir, "hosted_websites")
        val targetDir = File(baseDir, websiteName.replace(Regex("[^a-zA-Z0-9_-]"), "_"))
        if (targetDir.exists()) {
            targetDir.deleteRecursively()
        }
        targetDir.mkdirs()

        val inputStream: InputStream = context.contentResolver.openInputStream(zipUri)
            ?: throw IllegalArgumentException("Could not open ZIP stream for $zipUri")

        ZipInputStream(inputStream).use { zipInput ->
            var entry = zipInput.nextEntry
            while (entry != null) {
                val outputFile = File(targetDir, entry.name)
                
                // ZIP Slip Safeguard Verification
                if (!outputFile.canonicalPath.startsWith(targetDir.canonicalPath)) {
                    throw SecurityException("ZIP Slip Vulnerability Detected: entry ${entry.name} escapes target directory!")
                }

                if (entry.isDirectory) {
                    outputFile.mkdirs()
                } else {
                    outputFile.parentFile?.mkdirs()
                    FileOutputStream(outputFile).use { output ->
                        zipInput.copyTo(output)
                    }
                }
                zipInput.closeEntry()
                entry = zipInput.nextEntry
            }
        }

        targetDir
    }
}
