package dreammaker.android.expensetracker.ui.account.inputaccount

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import dreammaker.android.expensetracker.ui.model.UiDialog
import rahulstech.android.expensetracker.domain.model.Account
import java.math.BigDecimal

@Immutable
data class AccountInputUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val id: Long = 0,
    val name: String = "",
    val balance: String = "",
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val balanceError: Int? = null,
    val isSaving: Boolean = false,
    val showDialog: UiDialog = UiDialog.None,
    val showHelp: Boolean = false
) {
    fun reset(): AccountInputUiState {
        return copy(
            id = 0,
            name = "",
            balance = "",
            nameError = null,
            balanceError = null,
            isSaving = false,
            showDialog = UiDialog.None
        )
    }

    fun toAccount(): Account {
        val balance = balance.toBigDecimalOrNull() ?: BigDecimal.ZERO
        return Account(id = id, name = name, balance = balance)
    }
}

sealed interface AccountInputUiEvent {

    data object SaveAccount: AccountInputUiEvent

    data class NameChange(val name: String): AccountInputUiEvent

    data class BalanceChange(val balance: String): AccountInputUiEvent

    data object AddMoreAccount: AccountInputUiEvent

    data object DismissDialog: AccountInputUiEvent

    data object ShowHelp: AccountInputUiEvent

    data object DismissHelp: AccountInputUiEvent
}

sealed interface AccountInputUiEffect {

    data class ShowAccountLoadErrorAndExit(val cause: Throwable): AccountInputUiEffect

    data object ShowAccountNotFoundAndExit: AccountInputUiEffect

    data class ShowSaveSuccessful(val exit: Boolean): AccountInputUiEffect
}