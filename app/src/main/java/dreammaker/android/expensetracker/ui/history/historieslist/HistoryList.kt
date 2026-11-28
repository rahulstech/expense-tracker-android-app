package dreammaker.android.expensetracker.ui.history.historieslist

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import dreammaker.android.expensetracker.core.ui.component.NavigationUpIcon
import dreammaker.android.expensetracker.core.ui.component.ScreenScaffold
import dreammaker.android.expensetracker.core.ui.component.TopBarIconAction
import dreammaker.android.expensetracker.core.ui.component.TopBarTitle
import dreammaker.android.expensetracker.core.util.getMillisInDayStart
import dreammaker.android.expensetracker.ui.component.Chip
import dreammaker.android.expensetracker.ui.component.DropdownItem
import dreammaker.android.expensetracker.ui.component.DropdownSelector
import dreammaker.android.expensetracker.ui.component.EmptyListComponent
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.model.HistoryListItem
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryType

@Composable
fun HistoryListRoute(
    snackBarCallback: SnackBarCallback,
    onNavigate: (NavigationEvent)-> Unit,
    viewModel: HistoryListViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val histories = viewModel.histories.collectAsLazyPagingItems()
    val summary by viewModel.summary.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is HistoryListUiEffect.ShowDeleteSuccessful -> {

                }
            }
        }
    }

    HistoryListScreen(
        uiState = uiState,
        histories = histories,
        summary = summary,
        onNavUp = { onNavigate(NavigationEvent.Up) },
        onViewHistory = { onNavigate(NavigationEvent.To(AppDestination.ViewHistoryDetails(it.id))) },
        onUiEvent = viewModel::handleUiEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryListScreen(
    uiState: HistoryListUiState,
    histories: LazyPagingItems<HistoryListItem>,
    summary: FinancialSummary,
    onNavUp: ()-> Unit,
    onViewHistory: (History)-> Unit,
    onUiEvent: (HistoryListUiEvent)-> Unit
) {
    val refreshState = histories.loadState.refresh
    val isInitialLoading = refreshState is LoadState.Loading && histories.itemCount == 0
    val isEmpty = refreshState is LoadState.NotLoading && histories.itemCount == 0


    BackHandler(uiState.isSelecting) {
        onUiEvent(HistoryListUiEvent.ExitHistorySelection)
    }

    ScreenScaffold(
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
                TopBarIconAction(
                    Icons.Default.Delete,
                    enabled = !uiState.isDeleting
                ) {
                    onUiEvent(HistoryListUiEvent.DeleteHistories)
                }
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // filter and sorting inputs
            item(key = "filters", contentType = "filters") {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // sort by dropdown
                    DropdownSelector(
                        items = SortOrder.entries,
                        onItemSelected = { onUiEvent(HistoryListUiEvent.SortOrderChange(it)) },
                        anchor = {
                            AssistChip(
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                label = {
                                    Text(
                                        "Sort",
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
                                onClick = {},
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurface,
                                    trailingIconContentColor = MaterialTheme.colorScheme.onSurface,
                                    leadingIconContentColor = MaterialTheme.colorScheme.onSurface,
                                )
                            )
                        },
                        itemContent = { item ->
                            DropdownItem(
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
                    HistoryType.entries.forEach { type ->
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
                            label = stringResource(R.string.label_empty_history_list),
                            modifier = Modifier.fillParentMaxWidth()
                                .fillParentMaxHeight(.75f)
                        )
                    }
                }

                else -> {
                    // financial summary
                    item(key = "summary", contentType = "summary") {
                        FinancialSummary(summary)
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
    }
}