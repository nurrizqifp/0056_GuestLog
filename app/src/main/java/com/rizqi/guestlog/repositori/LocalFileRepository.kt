package com.rizqi.guestlog.repositori

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.rizqi.guestlog.modeldata.DownloadedCsvFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

interface LocalFileRepository {
    suspend fun saveCsvToDownloads(fileName: String, bytes: ByteArray): Result<DownloadedCsvFile>
    suspend fun listDownloadedCsvFiles(): List<DownloadedCsvFile>
    suspend fun deleteDownloadedCsvFile(file: DownloadedCsvFile): Boolean
    fun getViewableUri(file: DownloadedCsvFile): Uri
    suspend fun saveTempProofPdf(fileName: String, bytes: ByteArray): Uri
}

class AndroidLocalFileRepository(
    private val appContext: Context
) : LocalFileRepository {

    private val subFolder = "GuestLog"

    override suspend fun saveCsvToDownloads(
        fileName: String,
        bytes: ByteArray
    ): Result<DownloadedCsvFile> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = if (fileName.endsWith(".csv", ignoreCase = true)) {
                fileName
            } else {
                "$fileName.csv"
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = appContext.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                    put(
                        MediaStore.Downloads.RELATIVE_PATH,
                        "${Environment.DIRECTORY_DOWNLOADS}/$subFolder"
                    )
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Gagal membuat berkas di folder Download.")
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                    out.flush()
                } ?: error("Gagal menulis berkas CSV.")

                val doneValues = ContentValues().apply {
                    put(MediaStore.Downloads.IS_PENDING, 0)
                }
                resolver.update(uri, doneValues, null, null)

                DownloadedCsvFile(
                    uriString = uri.toString(),
                    displayName = safeName,
                    sizeBytes = bytes.size.toLong(),
                    dateModifiedMillis = System.currentTimeMillis(),
                    isMediaStore = true
                )
            } else {
                val dir = File(
                    appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    subFolder
                )
                if (!dir.exists()) dir.mkdirs()
                val target = File(dir, safeName)
                target.writeBytes(bytes)
                DownloadedCsvFile(
                    uriString = target.absolutePath,
                    displayName = safeName,
                    sizeBytes = target.length(),
                    dateModifiedMillis = target.lastModified(),
                    isMediaStore = false
                )
            }
        }
    }

    override suspend fun listDownloadedCsvFiles(): List<DownloadedCsvFile> =
        withContext(Dispatchers.IO) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val items = mutableListOf<DownloadedCsvFile>()
                val projection = arrayOf(
                    MediaStore.Downloads._ID,
                    MediaStore.Downloads.DISPLAY_NAME,
                    MediaStore.Downloads.SIZE,
                    MediaStore.Downloads.DATE_MODIFIED,
                    MediaStore.Downloads.RELATIVE_PATH
                )
                val selection = "${MediaStore.Downloads.RELATIVE_PATH} LIKE ?"
                val args = arrayOf("%$subFolder%")
                val sortOrder = "${MediaStore.Downloads.DATE_MODIFIED} DESC"

                appContext.contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    args,
                    sortOrder
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
                    val modCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DATE_MODIFIED)

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idCol)
                        val name = cursor.getString(nameCol) ?: "kehadiran.csv"
                        val size = cursor.getLong(sizeCol)
                        val modSec = cursor.getLong(modCol)
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            id
                        )
                        items.add(
                            DownloadedCsvFile(
                                uriString = contentUri.toString(),
                                displayName = name,
                                sizeBytes = size,
                                dateModifiedMillis = modSec * 1000L,
                                isMediaStore = true
                            )
                        )
                    }
                }
                items
            } else {
                val dir = File(
                    appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    subFolder
                )
                if (!dir.exists()) return@withContext emptyList()
                dir.listFiles { f -> f.isFile && f.name.endsWith(".csv", ignoreCase = true) }
                    ?.sortedByDescending { it.lastModified() }
                    ?.map { file ->
                        DownloadedCsvFile(
                            uriString = file.absolutePath,
                            displayName = file.name,
                            sizeBytes = file.length(),
                            dateModifiedMillis = file.lastModified(),
                            isMediaStore = false
                        )
                    } ?: emptyList()
            }
        }

    override suspend fun deleteDownloadedCsvFile(file: DownloadedCsvFile): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                if (file.isMediaStore) {
                    appContext.contentResolver.delete(Uri.parse(file.uriString), null, null) > 0
                } else {
                    File(file.uriString).delete()
                }
            }.getOrDefault(false)
        }

    override fun getViewableUri(file: DownloadedCsvFile): Uri {
        return if (file.isMediaStore) {
            Uri.parse(file.uriString)
        } else {
            FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                File(file.uriString)
            )
        }
    }

    override suspend fun saveTempProofPdf(fileName: String, bytes: ByteArray): Uri =
        withContext(Dispatchers.IO) {
            val proofsDir = File(appContext.cacheDir, "proofs")
            if (!proofsDir.exists()) proofsDir.mkdirs()
            val file = File(proofsDir, fileName)
            file.writeBytes(bytes)
            FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                file
            )
        }
}
