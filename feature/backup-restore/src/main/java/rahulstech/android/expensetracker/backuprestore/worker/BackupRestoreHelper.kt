package rahulstech.android.expensetracker.backuprestore.worker

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import rahulstech.android.expensetracker.backuprestore.Constants
import rahulstech.android.expensetracker.backuprestore.model.BackupFrequency
import rahulstech.android.expensetracker.backuprestore.worker.backup.LocalBackupWorker
import rahulstech.android.expensetracker.backuprestore.worker.restore.LocalRestoreWork
import java.util.concurrent.TimeUnit

object BackupRestoreHelper {

    private val TAG = BackupRestoreHelper::class.simpleName

    private fun getWorkManager(context: Context): WorkManager {
        return WorkManager.getInstance(context.applicationContext)
    }

    fun startBackup(context: Context) {
        val workManager = getWorkManager(context)
        backupOnce(workManager)
    }

    fun rescheduleBackup(context: Context, frequency: BackupFrequency) {
        val workManager = getWorkManager(context)
        when(frequency) {
            BackupFrequency.NEVER -> workManager.cancelUniqueWork(Constants.TAG_PERIODIC_BACKUP_WORK)
            BackupFrequency.DAILY -> backupPeriodic(workManager, 1, TimeUnit.DAYS.toMillis(1))
            BackupFrequency.WEEKLY -> backupPeriodic(workManager, 7, TimeUnit.DAYS.toMillis(7))
        }
    }

    fun startRestore(context: Context, backupFile: Uri) {
        val workManager = getWorkManager(context)

        val localWork = OneTimeWorkRequestBuilder<LocalRestoreWork>()
            .addTag(Constants.TAG_LOCAL_RESTORE_WORK)
            .setInputData(workDataOf(
                Constants.DATA_BACKUP_FILE_URI to backupFile.toString()
            ))
            .build()

        workManager.beginUniqueWork(
            Constants.TAG_RESTORE_WORK,
            ExistingWorkPolicy.KEEP,
            localWork
        ).enqueue()
    }

    fun cancelBackup(context: Context) {
        getWorkManager(context).cancelUniqueWork(Constants.TAG_BACKUP_WORK)
    }

    private fun backupPeriodic(workManager: WorkManager, days: Long, delayMillis: Long = 0) {
        val request = PeriodicWorkRequestBuilder<LocalBackupWorker>(days, TimeUnit.DAYS)
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            Constants.TAG_PERIODIC_BACKUP_WORK,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request
        )

        // must manually trigger the first work otherwise the periodic work will never run
        backupOnce(workManager)
    }

    private fun backupOnce(workManager: WorkManager) {
        val localWorker = OneTimeWorkRequestBuilder<LocalBackupWorker>()
            .addTag(Constants.TAG_LOCAL_BACKUP_WORK)
            .build()
        workManager.beginUniqueWork(
            Constants.TAG_BACKUP_WORK,
            ExistingWorkPolicy.KEEP,
            localWorker
        ).enqueue()

        Log.d(TAG, "backup started")
    }
}