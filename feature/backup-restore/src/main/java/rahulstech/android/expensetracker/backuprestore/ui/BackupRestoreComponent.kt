package rahulstech.android.expensetracker.backuprestore.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.DropdownAnchor
import dreammaker.android.expensetracker.core.ui.component.DropdownSelector
import dreammaker.android.expensetracker.core.ui.component.DropdownSelectorItem
import dreammaker.android.expensetracker.core.ui.component.MessageDialog
import dreammaker.android.expensetracker.core.ui.component.NavigationUpIcon
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.ui.component.YesNoDialog
import dreammaker.android.expensetracker.core.ui.helper.PreviewScreen
import rahulstech.android.expensetracker.backuprestore.Constants
import rahulstech.android.expensetracker.backuprestore.R
import rahulstech.android.expensetracker.backuprestore.model.BackupFrequency
import rahulstech.android.expensetracker.backuprestore.util.FileUtil
import rahulstech.android.expensetracker.backuprestore.worker.BackupRestoreHelper
import java.time.LocalDateTime

@Composable
fun BackupRestoreRoute(
    viewModel: BackupRestoreViewModel,
    onNavUp: () -> Unit,
    onStartBackup: () -> Unit,
    onChooseBackupFile: ()-> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    BackupRestoreScreen(
        uiState = uiState,
        onNavUp = onNavUp,
        onStartBackup = onStartBackup,
        onChooseBackupFile = onChooseBackupFile,
        onUiEvent = viewModel::handleUiEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreScreen(
    uiState: BackupRestoreActivityUiState,
    onNavUp: ()-> Unit,
    onStartBackup: () -> Unit,
    onChooseBackupFile: () -> Unit,
    onUiEvent: (BackupRestoreUiEvent)-> Unit,
) {
    ScreenScaffold(
        navigationIcon = {
            NavigationUpIcon(onClick = onNavUp)
        },
        title = {
            TopBarTitle(stringResource(R.string.activity_title_backup_restore))
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Backup Section
            SectionBackup(
                lastLocalBackupTime = uiState.lastLocalBackupTime,
                currentFrequency = uiState.backupFrequency,
                onStartBackup = onStartBackup,
                onFrequencyChange = {
                    onUiEvent(BackupRestoreUiEvent.ChangeBackupFrequency(it))
                }
            )

            // Restore Section
            SectionRestore(
                onRestoreLocal = {
                    onChooseBackupFile()
                }
            )
        }

        DialogComponent(uiState.showDialog, onUiEvent)
    }
}


@Composable
private fun SectionBackup(
    lastLocalBackupTime: LocalDateTime?,
    currentFrequency: BackupFrequency,
    onStartBackup: () -> Unit,
    onFrequencyChange: (BackupFrequency) -> Unit
) {
    SectionCard {
        Column(modifier = Modifier.fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.label_backup),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                stringResource(
                    R.string.description_local_backup,
                    FileUtil.getPublicBackupDirectoryRelative()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onStartBackup) {
                Text(stringResource(R.string.label_start_backup))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    R.string.label_last_local_backup_time,
                    lastLocalBackupTime?.format(Constants.LAST_BACKUP_TIME_FORMATTER) ?: stringResource(R.string.label_last_local_backup_time_never)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_auto_backup),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                FrequencyDropdown(
                    currentFrequency = currentFrequency,
                    onFrequencyChange = onFrequencyChange
                )
            }
        }
    }
}

@Composable
private fun SectionRestore(onRestoreLocal: ()-> Unit) {
    SectionCard {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.label_restore),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                stringResource(
                    R.string.description_local_restore,
                    FileUtil.getPublicBackupDirectoryRelative()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onRestoreLocal) {
                Text(stringResource(R.string.label_open_restore_local))
            }
        }
    }
}


@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ()-> Unit
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FrequencyDropdown(
    currentFrequency: BackupFrequency,
    onFrequencyChange: (BackupFrequency) -> Unit
) {
    DropdownSelector(
        items = BackupFrequency.entries.toList(),
        onChange = onFrequencyChange,
        anchor = { expanded, onToggle ->
            DropdownAnchor(
                label = stringResource(currentFrequency.label),
                expanded = expanded,
                onClick = onToggle
            )
        },
        item = { item ->
            DropdownSelectorItem(
                text = stringResource(item.label),
                selected = item == currentFrequency,
                modifier = Modifier.wrapContentWidth()
            )
        }
    )
}

@Composable
private fun DialogComponent(
    showDialog: BackupRestoreDialog,
    onUiEvent: (BackupRestoreUiEvent)-> Unit
) {
    val context = LocalContext.current

    when(showDialog) {
        is BackupRestoreDialog.Message -> {
            MessageDialog(
                body = showDialog.message,
                onDismiss = { onUiEvent(BackupRestoreUiEvent.DismissDialog) }
            )
        }

        is BackupRestoreDialog.ConfirmRestore -> {
            YesNoDialog(
                header = stringResource(R.string.label_attention),
                body = stringResource(R.string.message_warn_data_delete_on_restore),
                yesText = stringResource(dreammaker.android.expensetracker.core.R.string.label_ok),
                onYes = {
                    BackupRestoreHelper.startRestore(context, showDialog.uri)
                },
                noText = stringResource(dreammaker.android.expensetracker.core.R.string.label_dismiss),
                onNo = { onUiEvent(BackupRestoreUiEvent.DismissDialog) }
            )
        }

        else -> {}
    }
}


@PreviewScreen
@Composable
fun BackupRestoreScreenPreview() {

    var uiState by remember { mutableStateOf(BackupRestoreActivityUiState(
        lastLocalBackupTime = LocalDateTime.of(2026,2,3,13,55,0),
        backupFrequency = BackupFrequency.DAILY
    ))}

    ExpenseTrackerTheme {
        BackupRestoreScreen(
            uiState = uiState,
            onNavUp = {},
            onStartBackup = {},
            onChooseBackupFile = {},
            onUiEvent = {}
        )
    }
}
