package dreammaker.android.expensetracker.ui.history.viewhistory

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import dreammaker.android.expensetracker.ui.component.SnackBarCallback
import dreammaker.android.expensetracker.ui.navigation.NavigationEvent

@Composable
fun ViewHistoryRoute(
    snackBarCallback: SnackBarCallback,
    onNavigation: (NavigationEvent)-> Unit,
    viewModel: ViewHistoryViewModel = hiltViewModel()
) {}


