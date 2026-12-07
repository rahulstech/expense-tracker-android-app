package dreammaker.android.expensetracker.ui.history.historyinput

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.NavigationUpIcon
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarIconAction
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.ui.helper.PreviewScreen
import dreammaker.android.expensetracker.ui.component.DatePicker
import dreammaker.android.expensetracker.ui.component.FullScreenLoading
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.time.LocalDate


@Composable
fun CreditDebitInputScreen(
    uiState: HistoryInputUiState,
    onNavUp: ()-> Unit,
    onExit: ()-> Unit,
    onAddNewAccount: () -> Unit,
    onAddNewGroup: () -> Unit,
    onUiEvent: (HistoryInputUiEvent)-> Unit,
) {
    ScreenScaffold(
        navigationIcon = {
            NavigationUpIcon(onClick = onNavUp)
        },

        title = {
            TopBarTitle(
                when {
                    uiState.isEditing -> stringResource(uiState.inputType.editLabelResource)
                    else -> stringResource(uiState.inputType.addLabelResource)
                }
            )
        },

        actions = {
            if (!uiState.isLoading) {
                TopBarIconAction(
                    Icons.Rounded.Check,
                    enabled = !uiState.isSaving,
                    onClick = { onUiEvent(HistoryInputUiEvent.Save) }
                )
            }
        }
    ) {
        if (uiState.isLoading) {
            FullScreenLoading(
                stringResource(R.string.message_loading),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            )
        } else {
            CreditDebitInputForm(
                uiState = uiState,
                onUiEvent = onUiEvent,
                onAddNewAccount = onAddNewAccount,
                onAddNewGroup = onAddNewGroup
            )
        }

        HistoryInputDialogComponent(
            showDialog = uiState.showDialog,
            onDismiss =  { exit ->
                onUiEvent(HistoryInputUiEvent.DismissDialog)
                if (exit) onExit()
            },
            onAddMore = {
                onUiEvent(HistoryInputUiEvent.AddMore)
            }
        )
    }
}


@Composable
private fun CreditDebitInputForm(
    uiState: HistoryInputUiState,
    onUiEvent: (HistoryInputUiEvent) -> Unit,
    onAddNewAccount: () -> Unit,
    onAddNewGroup: () -> Unit,
    modifier: Modifier = Modifier,
) {

    val types = remember(uiState.inputType) {
        when(uiState.inputType) {
            AppDestination.HistoryInput.Type.INCOME_EXPENSE ->
                listOf(HistoryType.CREDIT_INCOME, HistoryType.DEBIT_EXPENSE)
            AppDestination.HistoryInput.Type.CREDIT_DEBIT ->
                listOf(HistoryType.CREDIT, HistoryType.DEBIT)
            else -> emptyList()
        }
    }


    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        item {
            DatePicker(
                selectedDate = uiState.date,
                onDateSelected = { onUiEvent(HistoryInputUiEvent.DateChange(it)) }
            )
        }

        item {
            AmountSection(
                amount = uiState.amount,
                onAmountChange = { onUiEvent(HistoryInputUiEvent.AmountChange(it)) },
                amountError = uiState.amountError?.let{ stringResource(it) },
                typeChooser = {
                    HistoryTypeChooser(
                        types = types,
                        selection = uiState.historyType,
                        onSelect = {
                            onUiEvent(HistoryInputUiEvent.HistoryTypeChange(it))
                        }
                    )
                }
            )
        }

        item {
            NotesSection(
                notes = uiState.note,
                onNotesChange = { onUiEvent(HistoryInputUiEvent.NoteChange(it)) }
            )
        }

        item {
            AccountSelectionSection(
                labelText = stringResource(R.string.label_account),
                data = SelectionDropdownData(
                    isLoading = uiState.isLoading,
                    options = uiState.allAccounts,
                    quickOptions = uiState.recentAccounts
                ),
                selectedAccount = uiState.sourceAccount,
                onAccountSelected = { onUiEvent(HistoryInputUiEvent.SourceAccountChange(it)) },
                onAddNewAccount = onAddNewAccount,
                errorText = uiState.sourceAccountError?.let { stringResource(it) }
            )
        }

        item {
            GroupSelectionSection(
                data = SelectionDropdownData(
                    isLoading = uiState.isLoading,
                    options = uiState.allGroups,
                    quickOptions = uiState.recentGroups
                ),
                selectedGroup = uiState.group,
                onGroupSelected = { onUiEvent(HistoryInputUiEvent.GroupChange(it)) },
                onAddNewGroup = onAddNewGroup
            )
        }
    }
}


//---------------------------
//  Preview
//---------------------------

@PreviewScreen
@Composable
fun CreditDebitInputScreenPreview() {
    val accounts = listOf(
        Account(name = "Main Checking (***4920)", id = 1),
        Account(name = "Savings", id = 2),
        Account(name = "Credit Card", id = 3)
    )
    val groups = listOf(
        Group(name = "Shopping", id = 1),
        Group(name = "Groceries", id = 2),
        Group(name = "Dining", id = 3)
    )

    var uiState by remember {
        mutableStateOf(
            HistoryInputUiState(
                inputType = AppDestination.HistoryInput.Type.CREDIT_DEBIT,
                isEditing = true,
                isLoading = true,
                id = 0L,
                date = LocalDate.now(),
                group = null,
                sourceAccount = null,
                amount = "",
                historyType = HistoryType.DEBIT,
                note = "",
            )
        )
    }

    LaunchedEffect(Unit) {
        launch {
            delay(2000)
            uiState = uiState.copy(
                isLoading = false,
                id = 1L,
                date = LocalDate.now(),
                group = groups[0],
                sourceAccount = accounts[0],
                amount = "125.50",
                historyType = HistoryType.DEBIT,
                note = "Grocery shopping at local market",
            )
        }

        launch {
            delay(5000)
            uiState = uiState.copy(
                isLoading = false,
                recentAccounts = listOf(accounts[0],accounts[2]),
                allAccounts = accounts
            )
        }

        launch {
            delay(3500)
            uiState = uiState.copy(
                isLoading = false,
                recentGroups = listOf(groups[1],groups[2]),
                allGroups = groups
            )
        }
    }

    ExpenseTrackerTheme {
        CreditDebitInputScreen(
            uiState = uiState,
            onNavUp = {},
            onExit = {},
            onUiEvent = {
                when(it) {
                    is HistoryInputUiEvent.DateChange -> {
                        uiState = uiState.copy(date = it.date)
                    }
                    is HistoryInputUiEvent.AmountChange -> {
                        uiState = uiState.copy(amount = it.amount)
                    }
                    is HistoryInputUiEvent.SourceAccountChange -> {
                        uiState = uiState.copy(sourceAccount = it.account)
                    }
                    is HistoryInputUiEvent.DestinationAccountChange -> {
                        uiState = uiState.copy(destinationAccount = it.account)
                    }
                    is HistoryInputUiEvent.GroupChange -> {
                        uiState = uiState.copy(group = it.group)
                    }
                    is HistoryInputUiEvent.NoteChange -> {
                        uiState = uiState.copy(note = it.note)
                    }
                    else -> {}
                }
            },
            onAddNewAccount = {},
            onAddNewGroup = {}
        )
    }
}
