package dreammaker.android.expensetracker.ui.group.inputgroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import dreammaker.android.expensetracker.ui.component.FullScreenLoading
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.component.SnackBarVisualsImpl
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import kotlinx.coroutines.delay


@Composable
fun GroupInputRoute(
    snackBarCallback: SnackBarCallback,
    onNavigate: (NavigationEvent)-> Unit,
    viewModel: GroupInputViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is GroupInputUiEffect.ShowGroupNotFoundAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(
                            message = context.getString(R.string.message_group_not_found),
                            duration = SnackbarDuration.Long,
                            withDismissAction = true,
                        ),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }
                is GroupInputUiEffect.ShowGroupLoadErrorAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(
                            message = context.getString(R.string.message_load_error),
                            duration = SnackbarDuration.Long,
                            withDismissAction = true,
                        ),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }
                is GroupInputUiEffect.ShowGroupSaveSuccessful -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_save_successful), withDismissAction = true),
                        null,null
                    )

                    if (effect.exit) {
                        onNavigate(NavigationEvent.Exit)
                    }
                }
            }
        }
    }

    GroupInputScreen(
        uiState = uiState,
        onNavUp = { onNavigate(NavigationEvent.Up) },
        onExit = { onNavigate(NavigationEvent.Exit) },
        onUiEvent = { viewModel.handleUiEvent(it) }
    )
}


@Composable
fun GroupInputScreen(
    uiState: GroupInputUiState,
    onNavUp: ()-> Unit,
    onExit: ()-> Unit,
    onUiEvent: (GroupInputUiEvent)-> Unit
) {
    ScreenScaffold(
        navigationIcon = {
            NavigationUpIcon(onClick = onNavUp)
        },
        title = {
            TopBarTitle(
                if (uiState.isEditing) {
                    stringResource(R.string.label_edit_group)
                }
                else {
                    stringResource(R.string.label_create_group)
                }
            )
        },
        actions = {
            TopBarIconAction(
                painterResource(R.drawable.ic_help),
                title = stringResource(R.string.label_help),
            ) {
                onUiEvent(GroupInputUiEvent.ShowHelp)
            }
        }
    ) {
        if (uiState.isLoading) {
            FullScreenLoading(
                stringResource(R.string.message_loading),
                modifier = Modifier.fillMaxSize().padding(16.dp)
            )
        }
        else {
            GroupInputFormComponent(
                uiState = uiState,
                onUiEvent = onUiEvent
            )
        }

        if (uiState.showHelp) {
            HelpComponent {
                onUiEvent(GroupInputUiEvent.DismissHelp)
            }
        }

        when (uiState.showDialog) {
            is UiDialog.SaveError -> {
                uiState.showDialog.Dialog( stringResource(R.string.message_group_save_unsuccessful)) {
                    onUiEvent(GroupInputUiEvent.DismissDialog)
                }
            }

            is UiDialog.AddMore -> {
                uiState.showDialog.Dialog(
                    onAddMore = {
                        onUiEvent(GroupInputUiEvent.AddMoreGroup)
                    },
                    onDismiss = {
                        onUiEvent(GroupInputUiEvent.DismissDialog)
                        onExit()
                    }
                )
            }

            is UiDialog.PendingSave -> {
                uiState.showDialog.Dialog()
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
                stringResource(R.string.label_what_is_group),
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                stringResource(R.string.message_what_is_group),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun GroupInputFormComponent(
    uiState: GroupInputUiState,
    onUiEvent: (GroupInputUiEvent)-> Unit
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
                onUiEvent(GroupInputUiEvent.NameChange(it))
            },
            label = {
                Text(stringResource(R.string.label_group_name))
            },
            placeholder = {
                Text(stringResource(R.string.placeholder_group_name))
            },
            modifier = Modifier.fillMaxWidth(),
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let {{
                Text(stringResource(it))
            }},
            trailingIcon = {
                if (uiState.name.isNotEmpty()) {
                    IconButton(onClick = {
                        onUiEvent(GroupInputUiEvent.NameChange(""))
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            singleLine = true
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onUiEvent(GroupInputUiEvent.SaveGroup) },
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



//--- Preview -----------------

@PreviewScreen
@Composable
fun GroupInputFormPreview() {
    var uiState by remember { mutableStateOf(GroupInputUiState(isEditing = true, isLoading = true)) }

    LaunchedEffect(Unit) {
        delay(5000)
        uiState = uiState.copy(
            isLoading = false,
            name = "Monthly Grocery"
        )
    }

    ExpenseTrackerTheme {
        GroupInputScreen(
            uiState = uiState,
            onNavUp = {},
            onExit = {},
            onUiEvent = { event ->
                when(event) {
                    is GroupInputUiEvent.ShowHelp -> {
                        uiState = uiState.copy(showHelp = true)
                    }

                    is GroupInputUiEvent.DismissHelp -> {
                        uiState = uiState.copy(showHelp = false)
                    }

                    is GroupInputUiEvent.NameChange -> {
                        uiState = uiState.copy(name = event.name)
                    }

                    else -> {}
                }
            }
        )
    }
}
