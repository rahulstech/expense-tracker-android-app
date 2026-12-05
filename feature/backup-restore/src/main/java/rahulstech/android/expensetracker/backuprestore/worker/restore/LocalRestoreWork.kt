package rahulstech.android.expensetracker.backuprestore.worker.restore

import android.content.Context
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dreammaker.android.expensetracker.database.IExpenseDatabase
import kotlinx.coroutines.CancellationException
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import rahulstech.android.expensetracker.backuprestore.Constants
import rahulstech.android.expensetracker.backuprestore.R
import rahulstech.android.expensetracker.backuprestore.receiver.WorkBroadcastReceiver
import rahulstech.android.expensetracker.backuprestore.util.FileUtil
import rahulstech.android.expensetracker.backuprestore.util.createRestoreNotification

@HiltWorker
class LocalRestoreWork @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: IExpenseDatabase
): CoroutineWorker(context, params) {

    companion object {
        private val TAG = LocalRestoreWork::class.simpleName
    }

    override suspend fun doWork(): Result {

        // get the backup file uri
        val backupFile = getBackupFileUri()

        try {
            // start restore
            doRestore(backupFile)

            // restart app
            notifyRestartApp()
        }
        catch (ex: CancellationException) {
            throw ex
        }
        catch (cause: Exception) {
            // handler restore error
            Log.e(TAG, "restore failed with exception ", cause)
            return Result.failure()
        }

        // otherwise return success
        return Result.success()
    }

    private fun doRestore(backupFile: Uri) {
        FileUtil.openInputStream(applicationContext, backupFile).use { inputStream ->
            val tais = TarArchiveInputStream(GzipCompressorInputStream(inputStream))
            tais.nextEntry?.let {
                restoreDatabase(it, tais)
            }
        }
    }

    private fun restoreDatabase(entry: TarArchiveEntry, tais: TarArchiveInputStream) {
        if (entry.isFile && entry.name == Constants.ENTRY_DB_FILE) {
            db.restoreDatabase(applicationContext, tais)
        }
        else {
            throw IllegalStateException("can not restore database from tar entry." +
                    "required entry name=\"${Constants.ENTRY_DB_FILE}\" and isFile=true;" +
                    "but found name=\"${entry.name}\" isFile = ${entry.isFile}")
        }
    }

    private fun startForeground() {
        val message = applicationContext.getString(R.string.notification_message_restore)
        val notification = createRestoreNotification(applicationContext,message)
        val foregroundInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ForegroundInfo(Constants.RESTORE_NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(Constants.RESTORE_NOTIFICATION_ID, notification)
        }
        setForegroundAsync(foregroundInfo)
    }

    private fun getBackupFileUri(): Uri {
        val path = inputData.getString(Constants.DATA_BACKUP_FILE_URI)
            ?: throw IllegalStateException(
                "no backup file uri found in inputData; " +
                    "add an InputData with key ${Constants.DATA_BACKUP_FILE_URI} while starting RestoreWorker"
            )
        return path.toUri()
    }

    private fun notifyRestartApp() {
        WorkBroadcastReceiver.notifyRestartApp(applicationContext)
    }
}