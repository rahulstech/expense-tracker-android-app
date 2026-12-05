package rahulstech.android.expensetracker.backuprestore.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import rahulstech.android.expensetracker.backuprestore.Constants
import rahulstech.android.expensetracker.backuprestore.settings.AgentSettingsProvider
import rahulstech.android.expensetracker.backuprestore.worker.BackupRestoreHelper
import javax.inject.Inject

@AndroidEntryPoint
class WorkBroadcastReceiver: BroadcastReceiver() {

    @Inject lateinit var agentSettingsProvider: AgentSettingsProvider

    companion object {
        const val ACTION_CANCEL_WORK = "rahulstech.android.expensetracker.action.CANCEL_WORK"

        const val ACTION_UPDATE_LAST_BACKUP_MILLIS = "rahulstech.android.expensetracker.action.UPDATE_LAST_BACKUP_MILLIS"

        const val ACTION_RESTART_APP = "rahulstech.android.expensetracker.action.RESTART_APP"

        const val EXTRA_WORK_NAME = "extra_work_name"



        fun createCancelWorkIntent(context: Context, workName: String): Intent {
            return Intent(context.applicationContext, WorkBroadcastReceiver::class.java).apply {
                action = ACTION_CANCEL_WORK
                putExtra(EXTRA_WORK_NAME, workName)
            }
        }

        fun notifyRestartApp(context: Context) {
            val intent = Intent(context.applicationContext, WorkBroadcastReceiver::class.java).apply {
                action = ACTION_RESTART_APP
            }
            context.sendBroadcast(intent)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val action = intent.action
        when(action) {
            ACTION_CANCEL_WORK -> cancelWork(appContext, intent)
            ACTION_UPDATE_LAST_BACKUP_MILLIS -> updateLastBackupMillis()
            ACTION_RESTART_APP -> restartApp(context)
        }
    }

    private fun cancelWork(appContext: Context, intent: Intent) {
        val workName = intent.getStringExtra(EXTRA_WORK_NAME)
        if (workName == Constants.TAG_BACKUP_WORK) {
            BackupRestoreHelper.cancelBackup(appContext)
        }
    }

    private fun updateLastBackupMillis() {
        agentSettingsProvider.setLastLocalBackupNow()
    }

    private fun restartApp(context: Context) {
        val packageManager = context.packageManager
        val intent = packageManager.getLaunchIntentForPackage(context.packageName)
        val componentName = intent?.component
        val mainIntent = Intent.makeRestartActivityTask(componentName)

        // Required if calling from an Application context or non-Activity context
        mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        context.startActivity(mainIntent)
        Runtime.getRuntime().exit(0)
    }
}