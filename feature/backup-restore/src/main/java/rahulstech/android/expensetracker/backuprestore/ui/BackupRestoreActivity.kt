package rahulstech.android.expensetracker.backuprestore.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import rahulstech.android.expensetracker.backuprestore.R
import rahulstech.android.expensetracker.backuprestore.settings.AgentSettingsProvider
import rahulstech.android.expensetracker.backuprestore.worker.BackupRestoreHelper
import javax.inject.Inject

@AndroidEntryPoint
class BackupRestoreActivity : ComponentActivity() {

    companion object {
        private val TAG = BackupRestoreActivity::class.simpleName
    }

    @Inject
    lateinit var settings: AgentSettingsProvider

    private val viewModel: BackupRestoreViewModel by viewModels()

    private var permissionRequestLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(), this::onPermissionResult
    )

    private var openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(), this::onPickBackupFile
    )

    private var pendingTask: (()-> Unit)? = null

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                BackupRestoreRoute(
                    viewModel = viewModel,
                    onNavUp = { finish() },
                    onStartBackup = { askPermissionAndStartBackup() },
                    onChooseBackupFile = {
                        askPermissionsAndStartRestore()
                    }
                )
            }
        }
    }

    // event handlers

    private fun askPermissionAndStartBackup() {
        askPermissionsThenPerformAction {
            startBackup()
        }
    }

    private fun askPermissionsAndStartRestore() {
        askPermissionsThenPerformAction {
            openDocumentLauncher.launch(arrayOf("*/*"))
        }
    }


    private fun askPermissionsThenPerformAction(action: ()-> Unit) {
        val permissions: Array<String> = when {
            // Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.POST_NOTIFICATIONS) // notification permission not required
            Build.VERSION.SDK_INT <= 28 -> arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            else -> emptyArray()
        }
        if (permissions.isNotEmpty()) {
            runIfPermissionGranted(permissions) { action() }
        } else {
            action()
        }
    }

    private fun onPickBackupFile(uri: Uri?) {
        uri?.let {
            Log.d(TAG, "picked backup file uri $uri")
            viewModel.handleUiEvent(
                BackupRestoreUiEvent.ShowDialog(BackupRestoreDialog.ConfirmRestore(it))
            )
        }
            ?: viewModel.handleUiEvent(
                BackupRestoreUiEvent.ShowDialog(
                    BackupRestoreDialog.Message(getString(R.string.message_no_backup_file_picked))
                )
            )
    }

    // backup and restore

    private fun startBackup() {
        BackupRestoreHelper.startBackup(applicationContext)
    }

    // runtime permission related methods

    private fun runIfPermissionGranted(permissions: Array<String>, task: ()-> Unit) {
        if (hasPermission(permissions)) {
            task()
        } else {
            pendingTask = task
            permissionRequestLauncher.launch(permissions)
        }
    }

    private fun hasPermission(permissions: Array<String>): Boolean =
        permissions.all { permission ->
            PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this, permission)
        }

    private fun onPermissionResult(grants: Map<String, Boolean>) {
        pendingTask?.let { task ->
            val notGranted = grants.entries
                .filter { !it.value }
                .map { it.key }
            if (notGranted.isEmpty()) {
                task.invoke()
                pendingTask = null
            } else {
                // If some permissions are not granted, we might want to inform the user or just not run the task.
                // The original logic calls runIfPermissionGranted again, which might cause an infinite loop if user keeps denying.
                // For now, let's just clear the pending task if any not granted.
                pendingTask = null
            }
        }
    }
}
