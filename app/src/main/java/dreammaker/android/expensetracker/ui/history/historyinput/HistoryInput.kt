package dreammaker.android.expensetracker.ui.history.historyinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.component.SnackBarVisualsImpl
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HistoryInputRoute(
    route: AppDestination.HistoryInput,
    snackBarCallback: SnackBarCallback,
    onNavigation: (NavigationEvent)-> Unit,
    viewModel: HistoryInputViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collectLatest { effect ->
            when(effect) {
                is HistoryInputUiEffect.ShowLoadErrorAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_load_error), withDismissAction = true),
                        null, null
                    )
                    onNavigation(NavigationEvent.Exit)
                }
                is HistoryInputUiEffect.ShowNotFoundAndExit -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_history_not_found), withDismissAction = true),
                        null, null
                    )
                    onNavigation(NavigationEvent.Exit)
                }
                is HistoryInputUiEffect.ShowSaveSuccessful -> {
                    snackBarCallback(
                        SnackBarVisualsImpl(context.getString(R.string.message_save_successful)),
                        null, null
                    )
                    if (effect.exit) {
                        onNavigation(NavigationEvent.Exit)
                    }
                }
            }
        }
    }

    when(route.type) {
        AppDestination.HistoryInput.Type.CREDIT_DEBIT -> {
            CreditDebitInputScreen(
                uiState = uiState,
                onNavUp = { onNavigation(NavigationEvent.Up) },
                onExit = { onNavigation(NavigationEvent.Exit) },
                onAddNewAccount = { onNavigation(NavigationEvent.To(AppDestination.AddAccount)) },
                onAddNewGroup = { onNavigation(NavigationEvent.To(AppDestination.AddGroup)) },
                onUiEvent = { viewModel.handleUiEvent(it) }
            )
        }
        AppDestination.HistoryInput.Type.TRANSFER -> {
            TransferInputScreen(
                uiState = uiState,
                onNavUp = { onNavigation(NavigationEvent.Up) },
                onExit = { onNavigation(NavigationEvent.Exit) },
                onAddNewAccount = { onNavigation(NavigationEvent.To(AppDestination.AddAccount)) },
                onAddNewGroup = { onNavigation(NavigationEvent.To(AppDestination.AddGroup)) },
                onUiEvent = { viewModel.handleUiEvent(it) }
            )
        }
        AppDestination.HistoryInput.Type.INCOME_EXPENSE -> {
            IncomeExpenseInputScreen(
                uiState = uiState,
                onNavUp = { onNavigation(NavigationEvent.Up) },
                onExit = { onNavigation(NavigationEvent.Exit) },
                onAddNewAccount = { onNavigation(NavigationEvent.To(AppDestination.AddAccount)) },
                onAddNewGroup = { onNavigation(NavigationEvent.To(AppDestination.AddGroup)) },
                onUiEvent = { viewModel.handleUiEvent(it) }
            )
        }
    }
}