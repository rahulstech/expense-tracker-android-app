package dreammaker.android.expensetracker.ui.history.viewhistory

import androidx.compose.runtime.Immutable
import dreammaker.android.expensetracker.ui.model.UiDialog
import rahulstech.android.expensetracker.domain.model.History

@Immutable
data class ViewHistoryUiState(
    val isLoading: Boolean = false,
    val history: History? = null,
    val isDeleting: Boolean = false,
    val showDialog: UiDialog = UiDialog.None
)

sealed interface ViewHistoryUiEvent {

    data object DeleteHistory: ViewHistoryUiEvent

    data object ConfirmDelete: ViewHistoryUiEvent

    data object DismissDialog: ViewHistoryUiEvent
}

sealed interface ViewHistoryUiEffect {

    data object ShowNotFoundAndExit: ViewHistoryUiEffect

    data object ShowHistoryLoadErrorAndExit: ViewHistoryUiEffect

    data object ShowDeleteSuccessfulAndExit: ViewHistoryUiEffect
}