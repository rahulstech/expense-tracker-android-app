package dreammaker.android.expensetracker.ui.account.accountlist

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.Dropdown
import dreammaker.android.expensetracker.core.ui.component.DropdownItem
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarIconAction
import dreammaker.android.expensetracker.core.ui.helper.PreviewScreen
import dreammaker.android.expensetracker.core.ui.helper.shimmer
import dreammaker.android.expensetracker.ui.component.ETSearchField
import dreammaker.android.expensetracker.ui.component.EmptyListComponent
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.component.SnackBarVisualsImpl
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import dreammaker.android.expensetracker.ui.util.getTextColor
import dreammaker.android.expensetracker.util.toCurrencyString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.domain.model.Account
import java.math.BigDecimal

@Composable
fun AccountListRoute(
    snackBarCallback: SnackBarCallback,
    onNavigate: (NavigationEvent)-> Unit,
    viewModel: AccountsListViewModel = hiltViewModel()
) {
    val context = LocalContext.current
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is AccountListUiEffect.ShowDeleteAccountsSuccessful -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(
                            message = context.resources.getQuantityString(R.plurals.message_account_delete_successful,Int.MAX_VALUE),
                            withDismissAction = true,
                        ),
                        null, null
                    )
                }
            }
        }
    }

    AccountListScreen(
        uiState = uiState,
        onNavUp = { onNavigate(NavigationEvent.Up) },
        onCreateAccount = { onNavigate(NavigationEvent.To(AppDestination.AddAccount))},
        onViewAccount = { account ->
            onNavigate(NavigationEvent.To(AppDestination.ViewAccount(account.id)))
        },
        onUiEvent = {
            viewModel.handleEvent(it)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AccountListScreen(
    uiState: AccountListUiState,
    onNavUp: ()-> Unit,
    onCreateAccount: ()-> Unit,
    onViewAccount: (Account)-> Unit,
    onUiEvent: (AccountListUiEvent)-> Unit
) {
    var isFabVisible by rememberSaveable { mutableStateOf(true) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // available.y < 0 means scrolling down (finger moving up) -> hide
                // available.y > 0 means scrolling up (finger moving down) -> show
                if (available.y < -10f) {
                    isFabVisible = false
                } else if (available.y > 10f) {
                    isFabVisible = true
                }
                return Offset.Zero // Do not consume the scroll
            }
        }
    }

    BackHandler(uiState.isSelectingAccounts) {
        onUiEvent(AccountListUiEvent.ExitAccountsSelection)
    }

    ScreenScaffold(
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        title = {
            if (uiState.isSelectingAccounts) {
                Text(text = uiState.accountSelectionCount.toString())
            }
            else {
                Text(text = stringResource(R.string.title_account_list))
            }
        },
        actions = {
            if (uiState.isSelectingAccounts) {
                Dropdown(
                    items = listOf(stringResource(R.string.label_delete)),
                    onClickItem = {
                        onUiEvent(AccountListUiEvent.DeleteSelectedAccounts)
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
        navigationIcon = {
            if (uiState.isSelectingAccounts) {
                IconButton(onClick = { onUiEvent(AccountListUiEvent.ExitAccountsSelection) }) {
                    Icon(Icons.Default.Close, contentDescription = null)
                }
            }
            else {
                IconButton(onClick = onNavUp) {
                    Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = null)
                }
            }
        },
        floatingActionButton = {
            if (!uiState.isLoading) {
                AnimatedVisibility(
                    visible = isFabVisible,
                    enter = scaleIn(tween(200)) + fadeIn(tween(150)),
                    exit = scaleOut(tween(250)) + fadeOut(tween(200))
                ) {
                    FloatingActionButton(
                        onClick = onCreateAccount,
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.label_create_account)
                        )
                    }
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    items(
                        10, 
                        key = { "group_placeholder_$it" },
                        contentType = { "group_placeholder"}
                    ) {
                        AccountLoadingItemComponent()
                    }
                }
                
                else -> {
                    item {
                        ETSearchField(
                            value = uiState.queryText,
                            onValueChange = { onUiEvent(AccountListUiEvent.AccountSearchTextChange(it)) },
                            placeholderText = stringResource(R.string.label_search_account_name),
                            modifier = Modifier.fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                    
                    if (uiState.allAccounts.isEmpty()) {
                        item {
                            EmptyListComponent(
                                label = stringResource(R.string.label_no_account),
                                modifier = Modifier.fillParentMaxWidth().fillParentMaxHeight(.75f),
                            )
                        }
                    }
                    else {
                        items(items=uiState.allAccounts, key = { it.id }) { account ->
                            AccountItemComponent(
                                account,
                                uiState.isAccountSelected(account),
                                onClick = {
                                    if (uiState.isSelectingAccounts) {
                                        onUiEvent(AccountListUiEvent.ToggleAccountSelection(it))
                                    }
                                    else {
                                        onViewAccount(it)
                                    }
                                },
                                onLongClick = { onUiEvent(AccountListUiEvent.ToggleAccountSelection(it))}
                            )
                        }
                    }
                }
            }
        }

        AccountListDialogComponent(uiState.showDialog, onUiEvent)
    }
}

@Composable
private fun AccountLoadingItemComponent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
    ) {
        Box(modifier = Modifier.height(24.dp)
            .fillMaxWidth(fraction = .6f)
            .shimmer()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.height(20.dp)
            .fillMaxWidth(fraction = .4f)
            .shimmer()
        )

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AccountItemComponent(
    account: Account,
    isSelected: Boolean,
    onClick: (Account)-> Unit,
    onLongClick: (Account)-> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
            )
            .combinedClickable(
                enabled = true,
                onClick = { onClick(account) },
                onLongClick = { onLongClick(account) }
            )
            .padding(top = 12.dp, start = 16.dp, end = 16.dp)
    ) {
        Text(
            account.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            account.balance.toCurrencyString(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            color = account.balance.getTextColor()
        )

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun AccountListDialogComponent(
    showDialog: UiDialog,
    onUiEvent: (AccountListUiEvent) -> Unit
) {
    when (showDialog) {
        is UiDialog.ConfirmDelete -> {
            showDialog.Dialog(
                body = pluralStringResource(R.plurals.message_warning_delete_account, Int.MAX_VALUE, showDialog.data as Int),
                onConfirm = { onUiEvent(AccountListUiEvent.DeleteSelectedAccounts) },
                onDismiss = { onUiEvent(AccountListUiEvent.ExitAccountsSelection) }
                )
        }

        is UiDialog.PendingDelete -> {
            showDialog.Dialog()
        }

        is UiDialog.DeleteError -> {
            showDialog.Dialog(
                body = pluralStringResource(R.plurals.message_account_delete_unsuccessful, Int.MAX_VALUE)
            ) { onUiEvent(AccountListUiEvent.DismissDialog) }
        }

        else -> {}
    }
}


@PreviewScreen
@Composable
fun AccountListScreenPreview() {

    val allAccount = remember { listOf(
        Account(name = "Wallet", balance = BigDecimal("1500.00"), id = 1L ),
        Account(name = "Savings Bank Account", balance = BigDecimal("39560.83"), id = 2L),
        Account(name = "CA Account", balance = BigDecimal("150362.00"), id = 3L)
    ) }
    var uiState by  remember { mutableStateOf(AccountListUiState(isLoading = true)) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(5000)
        uiState = uiState.copy(
            isLoading = false,
            allAccounts = allAccount
        )
    }

    ExpenseTrackerTheme {
        AccountListScreen(
            uiState = uiState,
            onNavUp = {},
            onCreateAccount = {},
            onViewAccount = {},
            onUiEvent = { event ->
                when(event) {
                    is AccountListUiEvent.AccountSearchTextChange -> {
                        scope.launch(Dispatchers.IO) {
                            uiState = uiState.copy(
                                queryText = event.queryText,
                                allAccounts = allAccount.filter {
                                    it.name.contains(event.queryText, ignoreCase = true)
                                }
                            )
                        }

                    }
                    is AccountListUiEvent.ToggleAccountSelection -> {
                        uiState = uiState.copy(isSelectingAccounts = true).toggleAccountSelection(event.account)
                    }
                    is AccountListUiEvent.ExitAccountsSelection -> {
                        uiState = uiState.copy(isSelectingAccounts = false).clearAccountSelection()
                    }
                    else -> {}
                }
            }
        )
    }
}