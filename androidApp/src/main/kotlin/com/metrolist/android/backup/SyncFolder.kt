package com.metrolist.android.backup

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.net.toUri
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext

/**
 * A folder the user picks (any storage provider the system file picker offers, so a synced cloud or Syncthing folder
 * works) that holds one backup file. Every device that uses the folder writes its state there and offers to restore it
 * when the file is newer than what the device wrote or restored last. Nothing is restored without a question.
 */
object SyncFolder {
    const val FILE_NAME = "obscuretune-sync.zip"
    private const val MIME_TYPE = "application/zip"
    private const val MIN_EXPORT_INTERVAL_MILLIS = 30 * 60 * 1000L
    private const val EXPORT_WORK_NAME = "sync-folder-export"
    private val exportMutex = Mutex()

    /** The backup file in the folder and when it was last written. */
    data class Entry(
        val uri: Uri,
        val modified: Long,
    )

    fun treeUri(): Uri? =
        Settings.shared.syncFolderUri
            .takeIf { it.isNotBlank() }
            ?.toUri()

    /** Looks the file up in [tree]; null when the folder has none or cannot be read any more. */
    fun find(
        context: Context,
        tree: Uri,
    ): Entry? =
        runCatching {
            val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
            val columns =
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                )
            context.contentResolver.query(children, columns, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == FILE_NAME) {
                        return@runCatching Entry(DocumentsContract.buildDocumentUriUsingTree(tree, cursor.getString(0)), cursor.getLong(2))
                    }
                }
            }
            null
        }.getOrNull()

    /** The file when another device (or an earlier state) wrote it after this device last wrote or restored it. */
    fun newer(context: Context): Entry? {
        val entry = treeUri()?.let { find(context, it) } ?: return null
        return entry.takeIf { it.modified > Settings.shared.syncStamp }
    }

    /** Writes this device's backup into the folder and remembers the time of the file as the state of this device. */
    suspend fun export(
        context: Context,
        manager: BackupRestoreManager,
    ): Result<Unit> =
        exportMutex.withLock {
            withContext(Dispatchers.IO) {
                runCatching {
                    val tree = checkNotNull(treeUri()) { "No sync folder" }
                    val target =
                        find(context, tree)?.uri
                            ?: DocumentsContract.createDocument(
                                context.contentResolver,
                                DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree)),
                                MIME_TYPE,
                                FILE_NAME,
                            ) ?: error("Could not create the backup file")
                    manager.backup(target).getOrThrow()
                    Settings.shared.syncStamp = find(context, tree)?.modified ?: System.currentTimeMillis()
                    Settings.shared.syncLastExport = System.currentTimeMillis()
                }
            }
        }

    /** Asks for an export in the background, at most every half hour, and never over a newer file of another device. */
    fun requestExport(context: Context) {
        if (treeUri() == null) return
        if (System.currentTimeMillis() - Settings.shared.syncLastExport < MIN_EXPORT_INTERVAL_MILLIS) return
        WorkManager
            .getInstance(context)
            .enqueueUniqueWork(EXPORT_WORK_NAME, ExistingWorkPolicy.KEEP, OneTimeWorkRequestBuilder<SyncExportWorker>().build())
    }
}

class SyncExportWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        if (SyncFolder.treeUri() == null) return Result.success()
        // A newer file was written by another device and has not been looked at: keep it, the prompt at start decides.
        if (SyncFolder.newer(applicationContext) != null) return Result.success()
        val manager = BackupRestoreManager(applicationContext, GlobalContext.get().get<MusicDatabase>())
        return SyncFolder.export(applicationContext, manager).fold({ Result.success() }, { Result.retry() })
    }
}
