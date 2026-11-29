package dreammaker.android.expensetracker.ui.history.historyinput

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.time.LocalDate

sealed interface HistoryInputDialog {

    data object None: HistoryInputDialog

    data object PendingSave: HistoryInputDialog

    data class SaveError(val cause: Throwable): HistoryInputDialog

    data object AddMore: HistoryInputDialog
}

@Immutable
data class HistoryInputUiState(
    val inputType: AppDestination.HistoryInput.Type,
    val historyType: HistoryType,
    val id: Long = 0,
    val date: LocalDate = LocalDate.now(),
    val amount: String = "",
    val sourceAccount: Account? = null,
    val destinationAccount: Account? = null,
    val group: Group? = null,
    val note: String = "",
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    @param:StringRes val amountError: Int? = null,
    @param:StringRes val sourceAccountError: Int? = null,
    @param:StringRes val destinationAccountError: Int? = null,
    val dialog: HistoryInputDialog = HistoryInputDialog.None,

    val isAccountLoading: Boolean = false,
    val isGroupLoading: Boolean = false,
    val recentAccounts: List<Account> = emptyList(),
    val allAccounts: List<Account> = emptyList(),
    val recentGroups: List<Group> = emptyList(),
    val allGroups: List<Group> = emptyList()
) {

    fun resetInputErrors(): HistoryInputUiState = this.copy(
        amountError = null,
        sourceAccountError = null,
        destinationAccountError = null
    )

    fun reset(): HistoryInputUiState = this.copy(
        isLoading = false,
        isSaving = false,
        id = 0,
        amount = "",

//      date, accounts, group are not reset to keep as last choice
//        date = LocalDate.now()
//        sourceAccount = null,
//        destinationAccount = null,
//        group = null,

        note = "",
        amountError = null,
        sourceAccountError = null,
        destinationAccountError = null,
        dialog = HistoryInputDialog.None
    )

    fun toHistory(): History {
        val amount = amount.toBigDecimal()
        val primaryAccountId = sourceAccount?.id
        val secondaryAccountId = destinationAccount?.id
        val groupId = group?.id
        val note = note.takeIf { it.isNotBlank() }
        return History(
            id = id,
            date = date,
            type = historyType,
            amount = amount,
            primaryAccountId = primaryAccountId,
            secondaryAccountId = secondaryAccountId,
            groupId = groupId,
            note = note
        )
    }
}

sealed interface HistoryInputUiEvent {

    data class DateChange(val date: LocalDate): HistoryInputUiEvent

    data class HistoryTypeChange(val type: HistoryType): HistoryInputUiEvent

    data class AmountChange(val amount: String): HistoryInputUiEvent

    data class NoteChange(val note: String): HistoryInputUiEvent

    data class SourceAccountChange(val account: Account?): HistoryInputUiEvent

    data class DestinationAccountChange(val account: Account?): HistoryInputUiEvent

    data class GroupChange(val group: Group?): HistoryInputUiEvent

    data object Save: HistoryInputUiEvent

    data object AddMore: HistoryInputUiEvent

    data object DismissDialog: HistoryInputUiEvent
}


sealed interface HistoryInputUiEffect {

    data class ShowLoadErrorAndExit(val cause: Throwable): HistoryInputUiEffect

    data object ShowNotFoundAndExit: HistoryInputUiEffect

    data class ShowSaveSuccessful(val exit: Boolean): HistoryInputUiEffect
}

data class ValidationErrorResult(
    @field:StringRes val amountError: Int? = null,
    @field:StringRes val sourceAccountError: Int? = null,
    @field:StringRes val destinationAccountError: Int? = null,
)