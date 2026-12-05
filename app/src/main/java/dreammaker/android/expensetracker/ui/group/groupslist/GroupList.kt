package dreammaker.android.expensetracker.ui.group.groupslist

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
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
import dreammaker.android.expensetracker.core.ui.component.NavigationUpIcon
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
import rahulstech.android.expensetracker.domain.model.Group
import java.math.BigDecimal

@Composable
fun GroupListRoute(
    snackBarCallback: SnackBarCallback,
    onNavigation: (NavigationEvent)-> Unit,
    viewModel: GroupListViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when(effect) {
                is GroupListUiEffect.ShowDeleteGroupsSuccessful -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(
                            message = context.resources.getQuantityString(
                                R.plurals.message_group_delete_successful, Int.MAX_VALUE
                            ),
                            withDismissAction = true,
                        ),
                        null, null
                    )
                }
            }
        }
    }

    GroupListScreen(
        uiState = uiState,
        onNavUp = {
            onNavigation(NavigationEvent.Up)
        },
        onCreateGroup = {
            onNavigation(NavigationEvent.To(AppDestination.AddGroup))
        },
        onViewGroup = {
            onNavigation(NavigationEvent.To(AppDestination.ViewGroup(it.id)))
        },
        onUiEvent = {
            viewModel.handleUiEvent(it)
        }
    )
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupListScreen(
    uiState: GroupListUiState,
    onNavUp: ()-> Unit,
    onCreateGroup: ()-> Unit,
    onViewGroup: (Group)-> Unit,
    onUiEvent: (GroupListUiEvent)-> Unit,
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

    BackHandler(uiState.isSelectingGroups) {
        onUiEvent(GroupListUiEvent.ExitGroupSelection)
    }

    ScreenScaffold(
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        title = {
            if (uiState.isSelectingGroups) {
                Text(text = uiState.groupSelectionCount.toString())
            }
            else {
                Text(text = stringResource(R.string.title_groups_list))
            }
        },
        actions = {
            if (uiState.isSelectingGroups) {
                Dropdown(
                    items = listOf(stringResource(R.string.label_delete)),
                    onClickItem = { onUiEvent(GroupListUiEvent.DeleteSelectedGroups) },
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
            if (uiState.isSelectingGroups) {
                IconButton(onClick = { onUiEvent(GroupListUiEvent.ExitGroupSelection) }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.label_exit_selection))
                }
            }
            else {
                NavigationUpIcon(onClick = onNavUp)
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
                        onClick = onCreateGroup,
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.label_create_group)
                        )
                    }
                }
            }
        },
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            
            when {
                uiState.isLoading -> {
                    items(
                        10, 
                        key = { "group_placeholder_$it" },
                        contentType = { "group_placeholder" }
                    ) {
                        GroupLoadingItemComponent()
                    }
                }
                
                else -> {
                    item {
                        ETSearchField(
                            modifier = Modifier.fillMaxWidth()
                                .padding(16.dp),
                            value = uiState.queryText,
                            onValueChange = {
                                onUiEvent(GroupListUiEvent.GroupSearchTextChange(it))
                            },
                            placeholderText = stringResource(R.string.label_search_group_name)
                        )
                    }
                    
                    if (uiState.allGroups.isEmpty()) {
                        item {
                            if (uiState.allGroups.isEmpty()) {
                                EmptyListComponent(
                                    label = stringResource(R.string.label_no_group),
                                    modifier = Modifier.fillParentMaxWidth().fillParentMaxHeight(.75f),
                                )
                            }
                        }
                    }
                    else {
                        items(
                            items = uiState.allGroups, 
                            key = { it.id },
                            contentType = { Group::class.java}
                        ) { group ->
                            GroupItemComponent(
                                group = group,
                                isSelected = uiState.isGroupSelected(group),
                                onClick = {
                                    if (uiState.isSelectingGroups) {
                                        onUiEvent(GroupListUiEvent.ToggleGroupSelection(it))
                                    }
                                    else {
                                        onViewGroup(it)
                                    }
                                },
                                onLongClick = {
                                    onUiEvent(GroupListUiEvent.ToggleGroupSelection(it))
                                }
                            )
                        }
                    }
                }
            }
        }

        GroupListDialogComponent(uiState.showDialog, onUiEvent)
    }
}

@Composable
private fun GroupLoadingItemComponent() {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(top = 12.dp, bottom = 12.dp, start = 16.dp, end = 16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(.7f)
                .height(28.dp)
                .shimmer()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier.fillMaxWidth(.45f)
                .height(24.dp)
                .shimmer()
        )

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(thickness = 1.dp, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupItemComponent(
    group: Group,
    isSelected: Boolean,
    onClick: (Group)-> Unit,
    onLongClick: (Group)-> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
            )
            .combinedClickable(
                enabled = true,
                onClick = { onClick(group) },
                onLongClick = { onLongClick(group) }
            )
            .padding(top = 12.dp, start = 16.dp, end = 16.dp)
    ) {
        Text(
            group.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            group.balance.toCurrencyString(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            color = group.balance.getTextColor()
        )

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}




@Composable
private fun GroupListDialogComponent(
    showDialog: UiDialog,
    onUiEvent: (GroupListUiEvent)-> Unit
) {
    when(showDialog) {
        is UiDialog.ConfirmDelete -> {
            showDialog.Dialog(
                pluralStringResource(R.plurals.message_warning_delete_group, Int.MAX_VALUE, showDialog.data as Int),
                onConfirm = {
                    onUiEvent(GroupListUiEvent.ConfirmDeleteSelectedGroup)
                },
                onDismiss = {
                    onUiEvent(GroupListUiEvent.DismissDialog)
                }
            )
        }

        is UiDialog.PendingDelete -> {
            showDialog.Dialog()
        }

        is UiDialog.DeleteError -> {
            showDialog.Dialog(body = pluralStringResource(R.plurals.message_group_delete_unsuccessful, Int.MAX_VALUE)) {
                onUiEvent(GroupListUiEvent.DismissDialog)
            }
        }

        else -> {}
    }
}

@PreviewScreen
@Composable
fun GroupListScreenPreview() {

    val allGroups = remember { listOf(
        Group(name = "Grocery", balance = BigDecimal("5500.00"), id = 1L ),
        Group(name = "Medicine", balance = BigDecimal("3000.83"), id = 2L),
        Group(name = "EMI", balance = BigDecimal("12500.00"), id = 3L)
    ) }
    var uiState by  remember { mutableStateOf(GroupListUiState(isLoading = true)) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(5000)
        uiState = uiState.copy(
            isLoading = false,
            allGroups = allGroups
        )
    }

    ExpenseTrackerTheme {
        GroupListScreen(
            uiState = uiState,
            onNavUp = {},
            onCreateGroup = {},
            onViewGroup = {},
            onUiEvent = { event ->
                when(event) {
                    is GroupListUiEvent.GroupSearchTextChange -> {
                        scope.launch(Dispatchers.IO) {
                            uiState = uiState.copy(
                                queryText = event.queryText,
                                allGroups = allGroups.filter {
                                    it.name.contains(event.queryText, ignoreCase = true)
                                }
                            )
                        }

                    }
                    is GroupListUiEvent.ToggleGroupSelection -> {
                        uiState = uiState.copy(isSelectingGroups = true)
                            .toggleGroupSelection(event.group)
                    }
                    is GroupListUiEvent.ExitGroupSelection -> {
                        uiState = uiState.copy(isSelectingGroups = false, showDialog = UiDialog.None)
                            .clearGroupSelection()
                    }
                    is GroupListUiEvent.DeleteSelectedGroups -> {
                        uiState = uiState.copy(showDialog = UiDialog.ConfirmDelete())
                    }
                    is GroupListUiEvent.ConfirmDeleteSelectedGroup -> {
                        scope.launch(Dispatchers.IO) {
                            uiState = uiState.copy(showDialog = UiDialog.PendingDelete)
                            delay(5000)
                            uiState = uiState.copy(showDialog = UiDialog.None)
                        }
                    }
                    else -> {}
                }
            }
        )
    }
}