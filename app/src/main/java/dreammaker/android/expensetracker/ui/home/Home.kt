package dreammaker.android.expensetracker.ui.home

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.ui.helper.PreviewScreen
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import dreammaker.android.expensetracker.ui.util.getTextColor
import dreammaker.android.expensetracker.util.Helpers
import dreammaker.android.expensetracker.util.toCurrencyString
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.backuprestore.ui.BackupRestoreActivity
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.HistoryTotalIncomeTotalExpense
import java.math.BigDecimal


@Composable
fun HomeRoute(
    onNavigation: (NavigationEvent) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onNavigateTo = { onNavigation(NavigationEvent.To(it)) },
        onDateRangeChange = viewModel::changeIncomeExpenseDateRange,
        onNavigateToBackupRestore = {
            context.startActivity(Intent(context, BackupRestoreActivity::class.java))
        }
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateTo: (AppDestination) -> Unit,
    onNavigateToBackupRestore: ()-> Unit,
    onDateRangeChange: (IncomeExpenseDateRange)-> Unit
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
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

    BackHandler(drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.fillMaxWidth(.8f),
                windowInsets = DrawerDefaults.windowInsets.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            ) {
                DrawerHeader(Helpers.getAppVersion(context).first)

                Spacer(modifier = Modifier.height(16.dp))

                NavigationDrawerItem(
                    label = {
                        Text(stringResource(R.string.label_backup_and_restore))
                    },
                    icon = {
                        Icon(
                            painterResource(rahulstech.android.expensetracker.backuprestore.R.drawable.sd_card),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigateToBackupRestore()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        ScreenScaffold(
            modifier = Modifier.nestedScroll(nestedScrollConnection),
            navigationIcon = {
                IconButton(onClick = { scope.launch { drawerState.open() }}) {
                    Icon(Icons.Rounded.Menu, contentDescription = null)
                }
            },
            title = {
                TopBarTitle(stringResource(R.string.app_name))
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = isFabVisible,
                    enter = slideInVertically(
                        animationSpec = tween(durationMillis = 250),
                        initialOffsetY = { fullHeight -> fullHeight * 2 }
                    ) + fadeIn(tween(200)),
                    exit = slideOutVertically(
                        animationSpec = tween(durationMillis = 250),
                        targetOffsetY = { fullHeight -> fullHeight * 2 }
                    ) + fadeOut(tween(200))
                ) {
                    ExtendedFloatingActionButton(
                        onClick = { onNavigateTo(AppDestination.HistoryInput.add(AppDestination.HistoryInput.Type.CREDIT_DEBIT)) },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(text = stringResource(R.string.label_add_credit_debit)) },
                        shape = MaterialTheme.shapes.extraLarge,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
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
                    onCreateAccount = { onNavigateTo(AppDestination.AddAccount) }
                )

                SectionRecentGroups(
                    isLoading = uiState.isGroupsLoading,
                    groups = uiState.groups,
                    onViewAll = { onNavigateTo(AppDestination.GroupList) },
                    onClickGroup = { onNavigateTo(AppDestination.ViewGroup(it.id)) },
                    onCreateGroup = { onNavigateTo(AppDestination.AddGroup) }
                )
            }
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
            onDateRangeChange = {},
            onNavigateToBackupRestore = {}
        )
    }
}
