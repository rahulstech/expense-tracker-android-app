package dreammaker.android.expensetracker.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.ui.helper.PreviewScreen
import dreammaker.android.expensetracker.core.ui.helper.shimmer
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import dreammaker.android.expensetracker.util.getTextColor
import dreammaker.android.expensetracker.util.toCurrencyString
import kotlinx.coroutines.delay
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.HistoryTotalIncomeTotalExpense
import java.math.BigDecimal


@Composable
fun HomeRoute(
    onNavigation: (NavigationEvent) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onNavigateTo = { onNavigation(NavigationEvent.To(it)) },
        onDateRangeChange = viewModel::changeIncomeExpenseDateRange
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateTo: (AppDestination) -> Unit,
    onDateRangeChange: (IncomeExpenseDateRange)-> Unit
) {
    ScreenScaffold(
        title = {
            TopBarTitle(stringResource(R.string.app_name))
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNavigateTo(AppDestination.HistoryInput.add(AppDestination.HistoryInput.Type.CREDIT_DEBIT)) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(text = stringResource(R.string.label_add_history)) },
                shape = MaterialTheme.shapes.extraLarge
            )
        },
        floatingActionButtonPosition = FabPosition.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SectionTotalBalance(
                isLoading = uiState.isBalanceLoading,
                totalBalance = uiState.totalAccountBalance.toCurrencyString(),
                balanceColor = uiState.totalAccountBalance.getTextColor()
            )

            SectionIncomeExpense(
                isLoading = uiState.isIncomeExpenseLoading,
                selectedRange = uiState.incomeExpenseDateRange,
                summary = uiState.totalIncomeExpense,
                onRangeSelected = onDateRangeChange,
                onAddIncomeExpenseClick = {
                    onNavigateTo(AppDestination.HistoryInput.add(AppDestination.HistoryInput.Type.INCOME_EXPENSE))
                },
                onViewIncomeExpenseClick = {
                    onNavigateTo(AppDestination.HistoryList.ofIncomeExpense())
                },
            )

            SectionRecentAccounts(
                isLoading = uiState.isAccountsLoading,
                accounts = uiState.accounts,
                onViewAll = { onNavigateTo(AppDestination.AccountList) },
                onAccountClick = { onNavigateTo(AppDestination.ViewAccount(it.id)) },
                onAddNewAccount = { onNavigateTo(AppDestination.AddAccount) }
            )

            SectionRecentGroups(
                isLoading = uiState.isGroupsLoading,
                groups = uiState.groups,
                onViewAll = { onNavigateTo(AppDestination.GroupList) },
                onGroupClick = { onNavigateTo(AppDestination.ViewGroup(it.id)) },
                onAddNewGroup = { onNavigateTo(AppDestination.AddGroup) }
            )

            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}

@Composable
fun SectionTotalBalance(
    isLoading: Boolean,
    totalBalance: String,
    balanceColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = stringResource(R.string.label_total_balance),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(0.65f)
                        .height(24.dp)
                        .shimmer()
                )
            } else {
                Text(
                    text = totalBalance,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = balanceColor
                )
            }
        }
    }
}


@Composable
fun SectionRecentAccounts(
    isLoading: Boolean,
    accounts: List<Account>,
    onViewAll: () -> Unit,
    onAccountClick: (Account) -> Unit,
    onAddNewAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionHeader(
            title = stringResource(R.string.label_accounts),
            onViewAll = onViewAll
        )

        when {
            isLoading -> {
                RecentItemsLoadingRow(modifier = Modifier.fillMaxWidth())
            }

            accounts.isEmpty() -> {
                EmptyRecentListComponent(
                    label = stringResource(R.string.label_empty_recent_account_list),
                    buttonLabel = stringResource(R.string.label_create_account),
                    onAdd = onAddNewAccount,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = accounts,
                        key = { "recent_account_${it.id}" },
                        contentType = { "recent_account" }
                    ) { account ->
                        RecentItemComponent(
                            icon = painterResource(R.drawable.ic_account_black),
                            name = account.name,
                            balance = account.balance,
                            onClick = { onAccountClick(account) },
                            modifier = Modifier.testTag("account_${account.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionRecentGroups(
    isLoading: Boolean,
    groups: List<Group>,
    onViewAll: () -> Unit,
    onGroupClick: (Group) -> Unit,
    onAddNewGroup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionHeader(
            title = stringResource(R.string.label_groups),
            onViewAll = onViewAll
        )
        when {
            isLoading -> {
                RecentItemsLoadingRow(modifier = Modifier.fillMaxWidth())
            }

            groups.isEmpty() -> {
                EmptyRecentListComponent(
                    label = stringResource(R.string.label_empty_recent_group_list),
                    buttonLabel = stringResource(R.string.label_create_group),
                    onAdd = onAddNewGroup,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = groups,
                        key = { "recent_group_${it.id}" },
                        contentType = { "recent_group" }
                    ) { group ->
                        RecentItemComponent(
                            icon = painterResource(R.drawable.ic_group_64),
                            name = group.name,
                            balance = group.balance,
                            onClick = { onGroupClick(group) },
                        )
                    }
                }

            }
        }
    }
}

@Composable
fun RecentItemsLoadingRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp, alignment = Alignment.Start)
    ) {
        repeat(3) {
            RecentItemLoadingComponent()
        }
    }
}



@PreviewScreen
@Composable
fun HomeScreenPreview() {

    var uiState by remember {
        mutableStateOf(
            HomeUiState(
                isBalanceLoading = true,
                isAccountsLoading = true,
                isGroupsLoading = true,
                isIncomeExpenseLoading = true
            )
        )
    }

    LaunchedEffect(Unit) {
        delay(2500)
        uiState = uiState.copy(
            isAccountsLoading = false,
            accounts = listOf(
                Account(id = 1, name = "Savings Bank Account", balance = BigDecimal("-5000.00")),
                Account(id = 2, name = "Checking", balance = BigDecimal("1200.00"))
            )
        )

        delay(1500)
        uiState = uiState.copy(
            isBalanceLoading = false,
            totalAccountBalance = BigDecimal("350005.00")
        )

        delay(1000)
        uiState = uiState.copy(
            isGroupsLoading = false,
            groups = listOf(
                Group(id = 1, name = "Household", balance = BigDecimal("450.00")),
                Group(id = 2, name = "Medical", balance = BigDecimal("530.00")),
                Group(id = 3, name = "Grocery", balance = BigDecimal("-1500.00"))
            )
        )

        delay(2000)
        uiState = uiState.copy(
            isIncomeExpenseLoading = false,
            totalIncomeExpense = HistoryTotalIncomeTotalExpense(BigDecimal("15000.00"), BigDecimal("12561.00"))
        )
    }

    ExpenseTrackerTheme {
        HomeScreen(
            uiState = uiState,
            onNavigateTo = {},
            onDateRangeChange = {}
        )
    }
}
