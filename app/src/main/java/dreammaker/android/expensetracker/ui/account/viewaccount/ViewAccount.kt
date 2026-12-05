package dreammaker.android.expensetracker.ui.account.viewaccount

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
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
import dreammaker.android.expensetracker.core.ui.helper.shimmer
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.component.SnackBarVisualsImpl
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import dreammaker.android.expensetracker.ui.util.getTextColor
import dreammaker.android.expensetracker.util.toCurrencyString
import kotlinx.coroutines.delay
import rahulstech.android.expensetracker.domain.model.Account
import java.math.BigDecimal

@Composable
fun ViewAccountRoute(
    snackBarCallback: SnackBarCallback,
    onNavigate: (NavigationEvent)-> Unit,
    viewModel: ViewAccountViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is ViewAccountUiEffect.ShowAccountLoadErrorAndExit -> {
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

                is ViewAccountUiEffect.ShowAccountNotFoundAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(
                            message = context.getString(R.string.message_account_not_found),
                            duration = SnackbarDuration.Long,
                            withDismissAction = true
                        ),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }

                is ViewAccountUiEffect.ShowAccountDeleteSuccessfulAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.resources.getQuantityString(
                                R.plurals.message_account_delete_successful, 1,
                                effect.account.name
                            ), withDismissAction = true),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }
            }
        }
    }

    ViewAccountScreen(
        uiState = uiState,
        onNavUp = { onNavigate(NavigationEvent.Up) },
        onEditAccount = {
            onNavigate(NavigationEvent.To(AppDestination.EditAccount(it.id)))
        },
        onViewHistory = {
            onNavigate(NavigationEvent.To(AppDestination.HistoryList.ofAccount(it.id)))
        },
        onSendMoney = {
            onNavigate(
                NavigationEvent.To(AppDestination.HistoryInput.addForAccount(it.id, AppDestination.HistoryInput.Type.TRANSFER)))
        },
        onAddCreditDebit = {
            onNavigate(
                NavigationEvent.To(AppDestination.HistoryInput.addForAccount(it.id, AppDestination.HistoryInput.Type.CREDIT_DEBIT)))
        },
        onAddIncomeExpense = {
            onNavigate(
                NavigationEvent.To(AppDestination.HistoryInput.addForAccount(it.id, AppDestination.HistoryInput.Type.INCOME_EXPENSE)))
        },
        onUiEvent = { event ->
            viewModel.handleUiEvent(event)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewAccountScreen(
    uiState: ViewAccountUiState,
    onNavUp: ()-> Unit,
    onEditAccount: (Account)-> Unit,
    onSendMoney: (Account) -> Unit,
    onViewHistory: (Account) -> Unit,
    onAddCreditDebit: (Account)-> Unit,
    onAddIncomeExpense: (Account)-> Unit,
    onUiEvent: (ViewAccountUiEvent)-> Unit
) {
    ScreenScaffold( 
        navigationIcon = { NavigationUpIcon(onClick = onNavUp) },
        title = { TopBarTitle(stringResource(R.string.label_account_details)) },
        actions = {
            if (!uiState.isLoading) {

                TopBarIconAction(Icons.Default.Edit, onClick = { onEditAccount(uiState.account)})

                Dropdown(
                    items = listOf(stringResource(R.string.label_delete)),
                    onClickItem = {
                        onUiEvent(ViewAccountUiEvent.DeleteAccount)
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
        },
    ) {
        if (uiState.isLoading) {
            AccountLoadingComponent()
        }
        else {
            AccountDetailsComponent(
                uiState.account,
                onViewAccountHistory = { onViewHistory(uiState.account) },
                onAddCreditDebit = onAddCreditDebit,
                onAddIncomeExpense = onAddIncomeExpense,
                onSendMoney = onSendMoney
            )
        }

        when(uiState.showDialog) {
            is UiDialog.ConfirmDelete -> {
                uiState.showDialog.Dialog(
                    body = pluralStringResource(R.plurals.message_warning_delete_account, 1, uiState.account.name),
                    onConfirm = {
                        onUiEvent(ViewAccountUiEvent.ConfirmDeleteAccount)
                    },
                    onDismiss = {
                        onUiEvent(ViewAccountUiEvent.DismissDialog)
                    }
                )
            }

            is UiDialog.PendingDelete -> {
                uiState.showDialog.Dialog()
            }

            is UiDialog.DeleteError -> {
                uiState.showDialog.Dialog(body  = pluralStringResource(R.plurals.message_account_delete_unsuccessful, 1)) {
                    onUiEvent(ViewAccountUiEvent.DismissDialog)
                }
            }

            else -> {}
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountLoadingComponent() {
    Column(
        modifier = Modifier.fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(.45f)
                    .height(22.dp)
                    .shimmer()
                )

                Box(modifier = Modifier.fillMaxWidth(.6f)
                    .height(26.dp)
                    .shimmer()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, alignment = Alignment.CenterHorizontally),
                ) {
                    repeat(2) {
                        Box(
                            modifier = Modifier.size(height = 36.dp, width = 110.dp)
                                .clip(MaterialTheme.shapes.extraLarge)
                                .shimmer()
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(72.dp)
                .clip(MaterialTheme.shapes.medium)
                .shimmer()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountDetailsComponent(
    account: Account,
    onViewAccountHistory: (Account) -> Unit,
    onSendMoney: (Account) -> Unit,
    onAddCreditDebit: (Account) -> Unit,
    onAddIncomeExpense: (Account) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    account.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    account.balance.toCurrencyString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = account.balance.getTextColor()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = { onSendMoney(account)}) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )

                        Text(
                            stringResource(R.string.label_send_money),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp)
                                .basicMarquee()
                        )
                    }

                    Dropdown(
                        modifier = Modifier.weight(1f),
                        items = listOf(AppDestination.HistoryInput.Type.CREDIT_DEBIT, AppDestination.HistoryInput.Type.INCOME_EXPENSE),
                        onClickItem = { item ->
                            when(item) {
                                AppDestination.HistoryInput.Type.CREDIT_DEBIT -> onAddCreditDebit(account)
                                AppDestination.HistoryInput.Type.INCOME_EXPENSE -> onAddIncomeExpense(account)
                                else -> {}
                            }
                        },
                        anchor = { _, onToggle ->
                            OutlinedButton(onClick = onToggle) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )

                                Text(
                                    stringResource(R.string.label_add_history),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                        .basicMarquee()
                                )
                            }
                        },
                        item = { item ->
                            DropdownItem(stringResource(item.addLabelResource))
                        }
                    )
                }


            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onViewAccountHistory(account) },
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = MaterialTheme.shapes.medium
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.ic_history),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )

                Text(
                    stringResource(R.string.label_view_history),
                    style = MaterialTheme.typography.bodyLarge,
                )

                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@PreviewScreen
@Composable
fun ViewAccountScreenPreview() {

    var uiState by remember{ mutableStateOf(ViewAccountUiState(isLoading = true)) }

    LaunchedEffect(Unit) {
        delay(2000)
        uiState = uiState.copy(isLoading = false, account = Account("Wallet", BigDecimal("2000000.00"), 1))
    }

    ExpenseTrackerTheme {
        ViewAccountScreen(
            uiState = uiState,
            onNavUp = {},
            onEditAccount = {},
            onViewHistory = {},
            onSendMoney = {},
            onAddCreditDebit = {},
            onAddIncomeExpense = {},
            onUiEvent = {}
        )
    }
}