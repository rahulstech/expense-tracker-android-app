package dreammaker.android.expensetracker.ui.history.historieslist

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.component.Dropdown
import dreammaker.android.expensetracker.core.ui.component.DropdownItem
import dreammaker.android.expensetracker.core.ui.component.DropdownSelector
import dreammaker.android.expensetracker.core.ui.component.DropdownSelectorItem
import dreammaker.android.expensetracker.core.ui.component.MessageDialog
import dreammaker.android.expensetracker.core.ui.component.NavigationUpIcon
import dreammaker.android.expensetracker.core.ui.component.ProgressDialog
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarIconAction
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.util.getMillisInDayStart
import dreammaker.android.expensetracker.ui.component.AddHistoryFab
import dreammaker.android.expensetracker.ui.component.EmptyListComponent
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.component.SnackBarVisualsImpl
import dreammaker.android.expensetracker.ui.model.HistoryListItem
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import dreammaker.android.expensetracker.ui.util.Chip
import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryType
import rahulstech.android.expensetracker.domain.model.HistoryTypeTotal

@Composable
fun HistoryListRoute(
    snackBarCallback: SnackBarCallback,
    onNavigate: (NavigationEvent)-> Unit,
    viewModel: HistoryListViewModel = hiltViewModel()
) {

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val histories = viewModel.histories.collectAsLazyPagingItems()
    val summary by viewModel.summary.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is HistoryListUiEffect.ShowDeleteSuccessful -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_success_history_delete), withDismissAction = true),
                        null, null
                    )
                }
            }
        }
    }

    HistoryListScreen(
        uiState = uiState,
        histories = histories,
        summary = summary,
        onNavUp = { onNavigate(NavigationEvent.Up) },
        onViewHistory = { onNavigate(NavigationEvent.To(AppDestination.ViewHistory(it.id))) },
        onAddHistory = { onNavigate(NavigationEvent.To(it)) },
        onUiEvent = viewModel::handleUiEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryListScreen(
    uiState: HistoryListUiState,
    histories: LazyPagingItems<HistoryListItem>,
    summary: List<HistoryTypeTotal>,
    onNavUp: ()-> Unit,
    onAddHistory: (AppDestination.HistoryInput)-> Unit,
    onViewHistory: (History)-> Unit,
    onUiEvent: (HistoryListUiEvent)-> Unit
) {
    val refreshState = histories.loadState.refresh
    val isInitialLoading = refreshState is LoadState.Loading && histories.itemCount == 0
    val isEmpty = refreshState is LoadState.NotLoading && histories.itemCount == 0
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

    BackHandler(uiState.isSelecting) {
        onUiEvent(HistoryListUiEvent.ExitHistorySelection)
    }

    ScreenScaffold(
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        navigationIcon = {
            if (uiState.isSelecting) {
                NavigationUpIcon(
                    icon = Icons.Default.Clear,
                    onClick = { onUiEvent(HistoryListUiEvent.ExitHistorySelection) }
                )
            }
            else {
                NavigationUpIcon(onClick = onNavUp)
            }
        },
        title = {
            TopBarTitle(
                title = if (uiState.isSelecting) {
                    uiState.selections.size.toString()
                }
                else {
                    stringResource(R.string.label_history)
                }
            )
        },
        actions = {
            if (uiState.isSelecting) {
                Dropdown(
                    items = listOf(stringResource(R.string.label_delete)),
                    onClickItem = { onUiEvent(HistoryListUiEvent.DeleteHistories) },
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
        floatingActionButtonPosition = FabPosition.EndOverlay,
        floatingActionButton = {
            AnimatedVisibility(
                visible = isFabVisible,
                enter = scaleIn(tween(200)) + fadeIn(tween(150)),
                exit = scaleOut(tween(250)) + fadeOut(tween(200))
            ) {
                AddHistoryFab(
                    types = uiState.listMode.availableHistoryInputTypes,
                    onClickType = { type ->
                        onAddHistory(AppDestination.HistoryInput(uiState.listMode.availableHistoryInputMode, type))
                    }
                )
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // filter and sorting inputs
            item(key = "filters", contentType = "filters") {
                HistoryFilterComponent(uiState,onUiEvent)
            }

            when {
                isInitialLoading -> {
                    items(
                        count = 10,
                        key = { index -> "placeholder#$index" },
                        contentType = { HistoryListItem.Placeholder::class }
                    ) {
                        HistoryListPlaceholderComponent()
                    }
                }

                isEmpty -> {
                    item(key = "empty_list", contentType = "empty_list") {
                        EmptyListComponent(
                            label = stringResource(R.string.label_no_history),
                            modifier = Modifier.fillParentMaxWidth()
                                .fillParentMaxHeight(.75f)
                        )
                    }
                }

                else -> {
                    // financial summary
                    item(key = "summary", contentType = "summary") {
                        FinancialSummaryComponent(summary)
                    }

                    // history items
                    items(
                        count = histories.itemCount,
                        key = histories.itemKey { item ->
                            when (item) {
                                is HistoryListItem.Item -> "item_${item.data.id}"
                                is HistoryListItem.Header -> "header_${item.data.getMillisInDayStart()}"
                                is HistoryListItem.Placeholder -> "placeholder_${item.hashCode()}"
                            }
                        },
                        contentType = { it.javaClass }
                    ) { index ->
                        when (val item = histories[index]) {
                            is HistoryListItem.Header -> {
                                HistoryListHeaderComponent(item)
                            }

                            is HistoryListItem.Item -> {
                                val history = item.data
                                HistoryListItemComponent(
                                    history = history,
                                    selected = uiState.isSelected(history.id),
                                    onClick = {
                                        if (uiState.isSelecting) {
                                            onUiEvent(HistoryListUiEvent.ToggleHistorySelection(history))
                                        } else {
                                            onViewHistory(history)
                                        }
                                    },
                                    onLongClick = {
                                        if (!uiState.isSelecting) {
                                            onUiEvent(HistoryListUiEvent.ToggleHistorySelection(history))
                                        }
                                    },
                                )
                            }

                            else -> {
                                HistoryListPlaceholderComponent()
                            }
                        }
                    }
                }
            }

            item {
                when(histories.loadState.append) {
                    is LoadState.Loading -> {
                        HistoryListPlaceholderComponent()
                    }
                    is LoadState.Error -> {}
                    else -> {}
                }
            }
        }

        if (uiState.showDateChooser) {
            DateChooserBottomSheet(
                result = uiState.dateChooserResult,
                onResult = {
                    onUiEvent(HistoryListUiEvent.DateRangeChange(it))
                },
                onDismiss = {
                    onUiEvent(HistoryListUiEvent.DismissDateChooser)
                }
            )
        }

        HistoryListDialogComponent(uiState.showDialog, onUiEvent)
    }
}


@Composable
private fun HistoryFilterComponent(
    uiState: HistoryListUiState,
    onUiEvent: (HistoryListUiEvent)-> Unit
) {

    val types = remember(uiState.listMode) {
        when(uiState.listMode) {
            AppDestination.HistoryList.Mode.IncomeExpense -> listOf(HistoryType.CREDIT_INCOME, HistoryType.DEBIT_EXPENSE)
            else -> HistoryType.entries.toList()
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // sort by dropdown
        DropdownSelector(
            items = SortOrder.entries,
            onChange = { onUiEvent(HistoryListUiEvent.SortOrderChange(it)) },
            anchor = { _, onToggle ->
                AssistChip(
                    label = {
                        Text(
                            stringResource(R.string.label_sort),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    trailingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_list_sorting),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onToggle,
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        trailingIconContentColor = MaterialTheme.colorScheme.onSurface,
                        leadingIconContentColor = MaterialTheme.colorScheme.onSurface,
                    )
                )
            },
            item = { item ->
                DropdownSelectorItem(
                    stringResource(item.label),
                    uiState.sortBy == item,
                )
            }
        )

        // date range chooser
        AssistChip(
            label = {
                Text(
                    uiState.dateChooserResult.getLabel(),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            onClick = {
                onUiEvent(HistoryListUiEvent.ShowDateChooser)
            },
            shape = MaterialTheme.shapes.extraLarge,
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurface,
                trailingIconContentColor = MaterialTheme.colorScheme.onSurface,
                leadingIconContentColor = MaterialTheme.colorScheme.onSurface,
            )
        )

        // history types
        types.forEach { type ->
            type.Chip(
                selected = type in uiState.selectedTypes,
                onClick = {
                    onUiEvent(HistoryListUiEvent.ToggleHistoryTypeSelection(type))
                },
                labelStyle = MaterialTheme.typography.bodyLarge
            )
        }
    }
}


@Composable
private fun HistoryListDialogComponent(
    showDialog: UiDialog,
    onUiEvent: (HistoryListUiEvent) -> Unit
) {
    when(showDialog) {
        is UiDialog.ConfirmDelete -> {
            showDialog.Dialog(
                body = stringResource(R.string.message_warning_delete_history),
                onConfirm = {
                    onUiEvent(HistoryListUiEvent.ConfirmDeleteHistories())
                },
                onDismiss = {
                    onUiEvent(HistoryListUiEvent.DismissDialog)
                }
            )
        }

        is UiDialog.PendingDelete -> {
            ProgressDialog(
                stringResource(R.string.message_delete_progress),
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        }

        is UiDialog.DeleteError -> {
            MessageDialog(
                stringResource(R.string.message_fail_history_delete),
                onDismiss = { onUiEvent(HistoryListUiEvent.DismissDialog) }
            )
        }

        else -> {}
    }
}