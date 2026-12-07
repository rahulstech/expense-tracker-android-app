package dreammaker.android.expensetracker.ui.group.inputgroup

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import dreammaker.android.expensetracker.ui.model.UiDialog
import rahulstech.android.expensetracker.domain.model.Group
import java.math.BigDecimal

@Immutable
data class GroupInputUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val id: Long = 0,
    val name: String = "",
    private val balance: BigDecimal = BigDecimal.ZERO,
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val balanceError: Int? = null,
    val isSaving: Boolean = false,
    val showDialog: UiDialog = UiDialog.None,
    val showHelp: Boolean = false
) {

    fun toGroup(): Group {
        return Group(id=id,name=name,balance=balance)
    }
}

sealed interface GroupInputUiEvent {

    data class NameChange(val name: String): GroupInputUiEvent

    data object SaveGroup: GroupInputUiEvent

    data object AddMoreGroup: GroupInputUiEvent

    data object DismissDialog: GroupInputUiEvent

    data object ShowHelp: GroupInputUiEvent

    data object DismissHelp: GroupInputUiEvent
}

sealed interface GroupInputUiEffect {

    data object ShowGroupNotFoundAndExit: GroupInputUiEffect

    data class ShowGroupLoadErrorAndExit(val cause: Throwable): GroupInputUiEffect

    data class ShowGroupSaveSuccessful(val exit: Boolean): GroupInputUiEffect
}