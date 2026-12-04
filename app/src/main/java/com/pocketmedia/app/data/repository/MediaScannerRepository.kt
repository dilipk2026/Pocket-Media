package com.pocketmedia.app.data.repository

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.pocketmedia.app.database.dao.MediaFileDao
import com.pocketmedia.app.database.dao.MediaFolderDao
import com.pocketmedia.app.database.entity.MediaFileEntity
import com.pocketmedia.app.database.entity.MediaFolderEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaScannerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mediaFolderDao: MediaFolderDao,
    private val mediaFileDao: MediaFileDao
) {

    suspend fun scanFolder(folder: MediaFolderEntity) = withContext(Dispatchers.IO) {
        val folderUri = Uri.parse(folder.folderUri)
        val documentFile = DocumentFile.fromTreeUri(context, folderUri) ?: return@withContext

        mediaFileDao.deleteFilesForFolder(folder.id)
        val filesToInsert = mutableListOf<MediaFileEntity>()
        scanRecursively(documentFile, folder.id, "", filesToInsert)

        if (filesToInsert.isNotEmpty()) {
            mediaFileDao.insertAll(filesToInsert)
        }

        mediaFolderDao.insertOrUpdate(folder.copy(lastScannedAt = System.currentTimeMillis()))
    }

    private fun scanRecursively(
        directory: DocumentFile,
        folderId: Long,
        relativePath: String,
        outputList: MutableList<MediaFileEntity>
    ) {
        val files = directory.listFiles()
        for (file in files) {
            if (file.isDirectory) {
                scanRecursively(file, folderId, "$relativePath/${file.name}", outputList)
            } else if (file.isFile) {
                val name = file.name ?: "Unknown"
                val mime = file.type ?: getMimeType(name)
                val mediaType = categorizeMediaType(mime)
                outputList.add(
                    MediaFileEntity(
                        folderId = folderId,
                        displayName = name,
                        relativePath = "$relativePath/$name",
                        mimeType = mime,
                        fileSize = file.length(),
                        modifiedAt = file.lastModified(),
                        mediaType = mediaType
                    )
                )
            }
        }
    }

    private fun categorizeMediaType(mimeType: String): String {
        return when {
            mimeType.startsWith("video/") -> "VIDEO"
            mimeType.startsWith("audio/") -> "AUDIO"
            mimeType.startsWith("image/") -> "IMAGE"
            else -> "DOCUMENT"
        }
    }

    private fun getMimeType(filename: String): String {
        val ext = filename.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "flac" -> "audio/flac"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "pdf" -> "application/pdf"
            else -> "application/octet-stream"
        }
    }
}
