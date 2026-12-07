package dreammaker.android.expensetracker.ui.account.inputaccount

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.NavigationUpIcon
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarIconAction
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.ui.helper.PreviewScreen
import dreammaker.android.expensetracker.ui.component.AmountTextField
import dreammaker.android.expensetracker.ui.component.FullScreenLoading
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.component.SnackBarVisualsImpl
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@Composable
fun AccountInputRoute(
    snackBarCallback: SnackBarCallback,
    onNavigate: (NavigationEvent)-> Unit,
    viewModel: AccountInputViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is AccountInputUiEffect.ShowAccountLoadErrorAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(
                            message = context.getString(R.string.message_load_error),
                            withDismissAction = true,
                            duration = SnackbarDuration.Long
                        ),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }

                is AccountInputUiEffect.ShowAccountNotFoundAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(
                            message = context.getString(R.string.message_account_not_found),
                            withDismissAction = true,
                            duration = SnackbarDuration.Long
                        ),
                        null,null
                    )

                }

                is AccountInputUiEffect.ShowSaveSuccessful -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_save_successful)),
                        null,null
                    )
                    if (effect.exit) {
                        onNavigate(NavigationEvent.Exit)
                    }
                }
            }
        }
    }

    AccountInputScreen(
        uiState = uiState,
        onNavUp = { onNavigate(NavigationEvent.Up) },
        onExit = { onNavigate(NavigationEvent.Exit) },
        onUiEvent = { viewModel.handleUiEvent(it) }
    )
}

@Composable
fun AccountInputScreen(
    uiState: AccountInputUiState,
    onNavUp: ()-> Unit,
    onExit: ()-> Unit,
    onUiEvent: (AccountInputUiEvent)-> Unit
) {
    ScreenScaffold(
        title = {
            if (uiState.isEditing) {
                TopBarTitle(stringResource(R.string.label_edit_account))
            }
            else {
                TopBarTitle(stringResource(R.string.label_create_account))
            }
        },
        actions = {
            TopBarIconAction(
                painterResource(R.drawable.ic_help),
                title = stringResource(R.string.label_help),
            ) {
                onUiEvent(AccountInputUiEvent.ShowHelp)
            }
        },
        navigationIcon = {
            NavigationUpIcon(onClick = onNavUp)
        },
    ) {
        if (uiState.isLoading) {
            FullScreenLoading(
                stringResource(R.string.message_loading),
                modifier = Modifier.padding(16.dp)
            )
        }
        else {
            AccountInputFormComponent(
                uiState = uiState,
                onUiEvent = onUiEvent
            )
        }

        if (uiState.showHelp) {
            HelpComponent {
                onUiEvent(AccountInputUiEvent.DismissHelp)
            }
        }

        when (uiState.showDialog) {

            is UiDialog.PendingSave -> {
                uiState.showDialog.Dialog()
            }

            is UiDialog.SaveError -> {
                uiState.showDialog.Dialog(stringResource(R.string.message_account_save_unsuccessful)) {
                    onUiEvent(AccountInputUiEvent.DismissDialog)
                }
            }

            is UiDialog.AddMore -> {
                uiState.showDialog.Dialog(
                    onAddMore = {
                        onUiEvent(AccountInputUiEvent.AddMoreAccount)
                    },
                    onDismiss = {
                        // TODO: dismiss the exit
                        onUiEvent(AccountInputUiEvent.DismissDialog)
                        onExit()
                    }
                )
            }

            else -> {}
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelpComponent(onDismiss: () -> Unit) {

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.label_what_is_account),
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                stringResource(R.string.message_what_is_account),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun AccountInputFormComponent(
    uiState: AccountInputUiState,
    onUiEvent: (AccountInputUiEvent)-> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = uiState.name,
            onValueChange = {
                onUiEvent(AccountInputUiEvent.NameChange(it))
            },
            label = {
                Text(stringResource(R.string.label_account_name))
            },
            placeholder = {
                Text(
                    stringResource(R.string.placeholder_account_name),
                )
            },
            modifier = Modifier.fillMaxWidth(),
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let { { Text(stringResource(it)) } },
            trailingIcon = {
                if (uiState.name.isNotEmpty()) {
                    IconButton(onClick = { onUiEvent(AccountInputUiEvent.NameChange("")) }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true
        )

        AmountTextField(
            labelText = stringResource(R.string.label_balance),
            value = uiState.balance,
            onValueChange = {
                onUiEvent(AccountInputUiEvent.BalanceChange(it))
            },
            errorText = uiState.balanceError?.let { stringResource(it) },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onUiEvent(AccountInputUiEvent.SaveAccount) },
            enabled = !uiState.isSaving,
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            Text(
                stringResource(R.string.label_save),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}



@PreviewScreen
@Composable
fun AccountInputScreenPreview() {

    val scope = rememberCoroutineScope()
    var uiState by remember { mutableStateOf(AccountInputUiState(isEditing = true, isLoading = true)) }

    LaunchedEffect(Unit) {
        scope.launch {
            delay(2000)
            uiState = uiState.copy(
                isLoading = false,
                name = "Wallet",
                balance = "2000.00"
            )
        }
    }

    ExpenseTrackerTheme {
        AccountInputScreen(
            uiState = uiState,
            onNavUp = {},
            onExit = {},
            onUiEvent = { event ->
                when(event) {
                    is AccountInputUiEvent.ShowHelp -> {
                        uiState = uiState.copy(showHelp = true)
                    }

                    is AccountInputUiEvent.DismissHelp -> {
                        uiState = uiState.copy(showHelp = false)
                    }

                    is AccountInputUiEvent.NameChange -> {
                        uiState = uiState.copy(name = event.name)
                    }

                    else -> {}
                }
            }
        )
    }
}