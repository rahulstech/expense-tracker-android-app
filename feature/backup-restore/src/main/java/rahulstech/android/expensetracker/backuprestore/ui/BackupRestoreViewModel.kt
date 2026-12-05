package rahulstech.android.expensetracker.backuprestore.ui

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.backuprestore.model.BackupFrequency
import rahulstech.android.expensetracker.backuprestore.settings.AgentSettingsProvider
import rahulstech.android.expensetracker.backuprestore.worker.BackupRestoreHelper
import java.time.LocalDateTime
import javax.inject.Inject


sealed interface BackupRestoreDialog {

    data object None: BackupRestoreDialog

    data class Message(val message: String): BackupRestoreDialog

    data class ConfirmRestore(val uri: Uri): BackupRestoreDialog
}


@Immutable
data class BackupRestoreActivityUiState(
    val lastLocalBackupTime: LocalDateTime? = null,
    val backupFrequency: BackupFrequency = BackupFrequency.NEVER,
    val showDialog: BackupRestoreDialog = BackupRestoreDialog.None
)

sealed interface BackupRestoreUiEvent {

    data class ShowDialog(val dialog: BackupRestoreDialog): BackupRestoreUiEvent

    data object DismissDialog: BackupRestoreUiEvent

    data class ChangeBackupFrequency(val frequency: BackupFrequency): BackupRestoreUiEvent
}


@HiltViewModel
class BackupRestoreViewModel @Inject constructor(
    @param:ApplicationContext
    private val applicationContext: Context,
    private val agentSettingsProvider: AgentSettingsProvider,
): ViewModel() {

    private val _uiState = MutableStateFlow(BackupRestoreActivityUiState())

    val uiState: StateFlow<BackupRestoreActivityUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            launch {
                agentSettingsProvider.getLastLocalBackupLocalDateTimeFlow()
                    .collect { lastBackupTimestamp ->
                        _uiState.update {
                            it.copy(lastLocalBackupTime = lastBackupTimestamp)
                        }
                    }
            }

            launch {
                agentSettingsProvider.getBackupFrequencyFlow()
                    .collect { backupFrequency ->
                        _uiState.update {
                            it.copy(backupFrequency = backupFrequency)
                        }
                    }
            }
        }
    }

    fun handleUiEvent(event: BackupRestoreUiEvent) {
        when(event) {
            is BackupRestoreUiEvent.ShowDialog -> {
                _uiState.update {
                    it.copy(showDialog = event.dialog)
                }
            }

            is BackupRestoreUiEvent.DismissDialog -> {
                _uiState.update {
                    it.copy(showDialog = BackupRestoreDialog.None)
                }
            }

            is BackupRestoreUiEvent.ChangeBackupFrequency -> {
                changeBackupFrequency(event.frequency)
            }
        }
    }

    private fun changeBackupFrequency(newFrequency: BackupFrequency) {
        BackupRestoreHelper.rescheduleBackup(applicationContext, newFrequency)
        agentSettingsProvider.setBackupFrequency(newFrequency)
    }
}