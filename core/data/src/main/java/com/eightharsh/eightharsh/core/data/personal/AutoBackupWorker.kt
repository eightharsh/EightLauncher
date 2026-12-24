package com.eightharsh.eightharsh.core.data.personal

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.eightharsh.eightharsh.core.domain.personal.PersonalRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/** Once a week, writes a backup into the folder the user chose. Nothing leaves the phone unless that folder syncs. */
@HiltWorker
class AutoBackupWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val personal: PersonalRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = try {
        personal.runAutoBackup()
        Result.success()
    } catch (e: Exception) {
        Log.e(NAME, "Automatic backup failed: ${e.javaClass.simpleName}")
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }

    companion object {
        private const val NAME = "AutoBackup"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(7, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        fun cancel(context: Context) = WorkManager.getInstance(context).cancelUniqueWork(NAME)
    }
}

/** Dated files in a user-chosen folder, using only the Storage Access Framework (no storage permission). */
internal object AutoBackupFiles {
    private const val PREFIX = "eight-backup-"
    private const val SUFFIX = ".json"
    private const val KEEP = 4

    fun write(context: Context, tree: Uri, json: String) {
        val resolver = context.contentResolver
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val name = "$PREFIX${LocalDate.now()}$SUFFIX"
        // Replace today's file rather than piling up "(1)" copies.
        children(context, tree).filter { it.second == name }.forEach { DocumentsContract.deleteDocument(resolver, it.first) }
        val file = requireNotNull(DocumentsContract.createDocument(resolver, parent, "application/json", name)) { "Folder not writable" }
        requireNotNull(resolver.openOutputStream(file, "wt")).bufferedWriter().use { it.write(json) }
        children(context, tree)
            .filter { it.second.startsWith(PREFIX) && it.second.endsWith(SUFFIX) }
            .sortedByDescending { it.second }
            .drop(KEEP)
            .forEach { runCatching { DocumentsContract.deleteDocument(resolver, it.first) } }
    }

    private fun children(context: Context, tree: Uri): List<Pair<Uri, String>> {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val columns = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        return context.contentResolver.query(uri, columns, null, null, null)?.use { c ->
            buildList {
                while (c.moveToNext()) add(DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)) to (c.getString(1) ?: ""))
            }
        }.orEmpty()
    }
}
