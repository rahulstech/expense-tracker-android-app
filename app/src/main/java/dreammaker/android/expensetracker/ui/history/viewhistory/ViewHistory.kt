package dreammaker.android.expensetracker.ui.history.viewhistory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.Dropdown
import dreammaker.android.expensetracker.core.ui.component.DropdownItem
import dreammaker.android.expensetracker.core.ui.component.NavigationUpIcon
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarIconAction
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.ui.helper.PreviewScreen
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.component.SnackBarVisualsImpl
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import dreammaker.android.expensetracker.util.toHistoryInputType
import kotlinx.coroutines.delay
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.math.BigDecimal
import java.time.LocalDate


@Composable
fun ViewHistoryRoute(
    snackBarCallback: SnackBarCallback,
    onNavigation: (NavigationEvent)-> Unit,
    viewModel: ViewHistoryViewModel = hiltViewModel()
) {

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is ViewHistoryUiEffect.ShowNotFoundAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_history_not_found), withDismissAction = true, duration = SnackbarDuration.Long),
                        null,  null
                    )
                    onNavigation(NavigationEvent.Exit)
                }

                is ViewHistoryUiEffect.ShowHistoryLoadErrorAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_load_error), withDismissAction = true, duration = SnackbarDuration.Long),
                        null,  null
                    )
                    onNavigation(NavigationEvent.Exit)
                }

                is ViewHistoryUiEffect.ShowDeleteSuccessfulAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_success_history_delete), withDismissAction = true),
                        null,  null
                    )
                    onNavigation(NavigationEvent.Exit)
                }
            }
        }
    }

    ViewHistoryScreen(
        uiState = uiState,
        onNavUp = { onNavigation(NavigationEvent.Up) },
        onEdit = {
            onNavigation(
                NavigationEvent.To(AppDestination.HistoryInput.edit(it.id, it.type.toHistoryInputType()))
            )
        },
        onUiEvent = viewModel::handeUiEvent
    )
}

@Composable
private fun ViewHistoryScreen(
    uiState: ViewHistoryUiState,
    onNavUp: ()-> Unit,
    onEdit: (History)-> Unit,
    onUiEvent: (ViewHistoryUiEvent)-> Unit
) {
    ScreenScaffold(
        navigationIcon = {
            NavigationUpIcon(onClick = onNavUp)
        },
        title = {
            TopBarTitle(stringResource(R.string.label_history_details))
        },
        actions = {
            uiState.history?.let { history ->
                TopBarIconAction(
                    icon = Icons.Rounded.Edit,
                    onClick = { onEdit(history) }
                )

                Dropdown(
                    items = listOf(stringResource(R.string.label_delete)),
                    onClickItem = {
                        onUiEvent(ViewHistoryUiEvent.DeleteHistory)
                    },
                    anchor = { _, onToggle ->
                        TopBarIconAction(
                            Icons.Rounded.MoreVert,
                            onClick = onToggle
                        )
                    },
                    item = { item ->
                        DropdownItem(item)
                    }
                )
            }
        }
    ) {
        
        if (uiState.isLoading) {
            LoadingComponent()
        }
        
        uiState.history?.let { history ->
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // amount and type
                TypeAndAmountComponent(
                    history.type,
                    history.amount
                )

                // note
                NoteComponent(history.note ?: "")

                /**
                 * if type is transfer, show two sections
                 *   first the accounts
                 *   then the date and group
                 * else
                 *   one sections with account date and group
                 */

                history.takeIf { it.type == HistoryType.TRANSFER }?.let { history ->
                    AccountsOfTransferComponent(
                        srcAccount = history.primaryAccount ?: Account.DELECTED,
                        dstAccount = history.secondaryAccount ?: Account.DELECTED
                    )
                }

                DetailsComponent(
                    history.type,
                    history.date,
                    history.primaryAccount,
                    history.group
                )
            }
        }

        ViewHistoryDialogComponent(uiState.showDialog, onUiEvent)
    }
}




@PreviewScreen
@Composable
private fun ViewDebitHistoryScreenPreview() {
    var uiState by remember { mutableStateOf(ViewHistoryUiState(isLoading = true)) }

    LaunchedEffect(Unit) {
        delay(2000)
        uiState = uiState.copy(
            isLoading = false,
            history = History(
                1,
                LocalDate.now(),
                HistoryType.DEBIT,
                BigDecimal("150.00"),
                note = "digestive syrup",
                primaryAccountId = 5,
                groupId = 6,
                primaryAccount = Account(id = 5, name = "Saving Account"),
                group = Group(id = 6, name = "Medicine")
            )
        )
    }

    ExpenseTrackerTheme {
        ViewHistoryScreen(
            uiState = uiState,
            onNavUp = {},
            onEdit = {},
            onUiEvent = {}
        )
    }
}

@PreviewScreen
@Composable
private fun ViewTransferHistoryScreenPreview() {
    var uiState by remember { mutableStateOf(ViewHistoryUiState(isLoading = true)) }

    LaunchedEffect(Unit) {
        delay(2000)
        uiState = uiState.copy(
            isLoading = false,
            history = History(
                1,
                LocalDate.now(),
                HistoryType.TRANSFER,
                BigDecimal("25000.00"),
                note = "salary withdraw",
                primaryAccountId = 5,
                secondaryAccountId = 6,
                groupId = 7,
                primaryAccount = Account(id = 5, name = "Saving Account"),
                secondaryAccount = Account(id = 6, name = "Wallet"),
                group = Group(id = 7, name = "Salary")
            )
        )
    }

    ExpenseTrackerTheme {
        ViewHistoryScreen(
            uiState = uiState,
            onNavUp = {},
            onEdit = {},
            onUiEvent = {}
        )
    }
}
