package dreammaker.android.expensetracker.ui.group.viewgroup

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import rahulstech.android.expensetracker.domain.model.Group
import java.math.BigDecimal

@Composable
fun ViewGroupRoute(
    snackBarCallback: SnackBarCallback,
    onNavigate: (NavigationEvent)-> Unit,
    viewModel: ViewGroupViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is ViewGroupUiEffect.ShowGroupLoadErrorAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_load_error), withDismissAction = true, duration = SnackbarDuration.Long),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }

                is ViewGroupUiEffect.ShowGroupNotFoundAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_group_not_found), withDismissAction = true, duration = SnackbarDuration.Long),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }

                is ViewGroupUiEffect.ShowDeleteGroupSuccessfulAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.resources.getQuantityString(
                                R.plurals.message_account_delete_successful, 1,
                                effect.group.name
                            ), withDismissAction = true),
                        null,null
                    )
                    onNavigate(NavigationEvent.Exit)
                }
            }
        }
    }

    ViewGroupScreen(
        uiState = uiState,
        onNavUp = {
            onNavigate(NavigationEvent.Up)
        },
        onEditGroup = {
            onNavigate(NavigationEvent.To(AppDestination.EditGroup(it.id)))
        },
        onAddHistory = {
            onNavigate(NavigationEvent.To(it))
        },
        onViewHistory = {
            onNavigate(NavigationEvent.To(AppDestination.HistoryList.ofGroup(it.id)))
        },
        onUiEvent = viewModel::handleUiEvent
    )
}

@Composable
fun ViewGroupScreen(
    uiState: ViewGroupUiState,
    onNavUp: ()-> Unit,
    onEditGroup: (Group)-> Unit,
    onAddHistory: (AppDestination.HistoryInput)-> Unit,
    onViewHistory: (Group)-> Unit,
    onUiEvent: (ViewGroupUiEvent)-> Unit,
) {
    ScreenScaffold (
        title = {
            TopBarTitle(stringResource(R.string.label_group_details))
        },
        actions = {
            if (!uiState.isLoading) {

                TopBarIconAction(Icons.Default.Edit) {
                    onEditGroup(uiState.group)
                }

                Dropdown(
                    items = listOf(stringResource(R.string.label_delete)),
                    onClickItem = {
                        onUiEvent(ViewGroupUiEvent.DeleteGroup)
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
        navigationIcon = { NavigationUpIcon(onClick = onNavUp) },
    ) {
        if (uiState.isLoading) {
            GroupLoadingComponent()
        }
        else {
            GroupDetailsComponent(
                uiState.group,
                onViewGroupHistory = { onViewHistory(uiState.group) },
                onAddCreditDebit = {
                    onAddHistory(
                        AppDestination.HistoryInput.addForGroup(
                            it.id,
                            AppDestination.HistoryInput.Type.CREDIT_DEBIT
                        )
                    )
                },
                onAddIncomeExpense = {
                    onAddHistory(
                        AppDestination.HistoryInput.addForGroup(
                            it.id,
                            AppDestination.HistoryInput.Type.INCOME_EXPENSE
                        )
                    )
                },
            )
        }

        when(uiState.showDialog) {
            is UiDialog.ConfirmDelete -> {
                uiState.showDialog.Dialog(
                    body = pluralStringResource(R.plurals.message_warning_delete_group, 1, uiState.group.name),
                    onConfirm = {
                        onUiEvent(ViewGroupUiEvent.ConfirmDeleteGroup)
                    },
                    onDismiss = {
                        onUiEvent(ViewGroupUiEvent.DismissDialog)
                    }
                )
            }

            is UiDialog.PendingDelete -> {
                uiState.showDialog.Dialog()
            }

            is UiDialog.DeleteError -> {
                uiState.showDialog.Dialog(body  = pluralStringResource(R.plurals.message_group_delete_unsuccessful, 1)) {
                    onUiEvent(ViewGroupUiEvent.DismissDialog)
                }
            }

            else -> {}
        }
    }
}

@Composable
private fun GroupLoadingComponent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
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
                    Box(
                        modifier = Modifier.size(height = 36.dp, width = 110.dp)
                            .clip(MaterialTheme.shapes.extraLarge)
                            .shimmer()
                    )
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

@Composable
private fun GroupDetailsComponent(
    group: Group,
    onViewGroupHistory: (Group)-> Unit,
    onAddCreditDebit: (Group)-> Unit,
    onAddIncomeExpense: (Group)-> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
            .verticalScroll(rememberScrollState()),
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
                    group.name,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    group.balance.toCurrencyString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = group.balance.getTextColor()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Dropdown(
                    items = listOf(AppDestination.HistoryInput.Type.CREDIT_DEBIT, AppDestination.HistoryInput.Type.INCOME_EXPENSE),
                    onClickItem = { item ->
                        when(item) {
                            AppDestination.HistoryInput.Type.CREDIT_DEBIT -> onAddCreditDebit(group)
                            AppDestination.HistoryInput.Type.INCOME_EXPENSE -> onAddIncomeExpense(group)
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

        Surface(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onViewGroupHistory(group) },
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

    var uiState by remember{ mutableStateOf(ViewGroupUiState(isLoading = true)) }

    LaunchedEffect(Unit) {
        delay(2000)
        uiState = uiState.copy(isLoading = false, group = Group("Wallet", BigDecimal("1500.00"), 1))
    }

    ExpenseTrackerTheme {
        ViewGroupScreen(
            uiState = uiState,
            onNavUp = {},
            onEditGroup = {},
            onAddHistory = {},
            onViewHistory = {},
            onUiEvent = {}
        )
    }
}