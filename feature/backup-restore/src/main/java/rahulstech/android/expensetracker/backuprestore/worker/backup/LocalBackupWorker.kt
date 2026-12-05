package rahulstech.android.expensetracker.backuprestore.worker.backup

import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dreammaker.android.expensetracker.database.IExpenseDatabase
import kotlinx.coroutines.CancellationException
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream
import rahulstech.android.expensetracker.backuprestore.Constants
import rahulstech.android.expensetracker.backuprestore.R
import rahulstech.android.expensetracker.backuprestore.receiver.WorkBroadcastReceiver
import rahulstech.android.expensetracker.backuprestore.util.FileUtil
import rahulstech.android.expensetracker.backuprestore.util.createBackupNotification

@HiltWorker
class LocalBackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val db: IExpenseDatabase
): CoroutineWorker(context,parameters) {

    companion object {
        private val TAG = LocalBackupWorker::class.simpleName
    }

    override suspend fun doWork(): Result {

        // start backup and handle error
        try {
            doBackup()

            notifyBackupTime()
        }
        catch (ex: CancellationException) {
            throw ex
        }
        catch (cause: Exception) {
            Log.e(TAG, "backup failed with exception ", cause)
            return Result.failure()
        }

        // return result
        return Result.success()
    }

    private fun doBackup() {
        FileUtil.openPublicBackupFile(applicationContext, Constants.BACKUP_FILE_NAME).use { outputStream ->
            TarArchiveOutputStream(GzipCompressorOutputStream(outputStream)).use { tar ->
                val dbFile = db.getDatabaseFile(applicationContext)
                val entry = TarArchiveEntry(Constants.ENTRY_DB_FILE)
                entry.size = dbFile.length()
                tar.putArchiveEntry(entry)

                db.backupDatabase(applicationContext, tar)

                // IMPORTANT: close and finish properly after adding each entry, otherwise tar will corrupt
                tar.closeArchiveEntry()
                tar.finish()
            }
        }
    }

    private fun startForeground() {
        val message = applicationContext.getString(R.string.notification_message_backup)
        val notification = createBackupNotification(applicationContext,message)
        val foregroundInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ForegroundInfo(Constants.BACKUP_NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(Constants.BACKUP_NOTIFICATION_ID, notification)
        }
        setForegroundAsync(foregroundInfo)
    }

    private fun notifyBackupTime() {
        applicationContext.sendBroadcast(Intent(applicationContext, WorkBroadcastReceiver::class.java).apply {
            action = WorkBroadcastReceiver.ACTION_UPDATE_LAST_BACKUP_MILLIS
        })
    }
}