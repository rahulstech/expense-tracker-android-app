package dreammaker.android.expensetracker.ui.group.inputgroup

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import rahulstech.android.expensetracker.domain.model.Group
import java.math.BigDecimal

sealed interface GroupInputDialogType {

    data object None: GroupInputDialogType

    data object PendingSave: GroupInputDialogType

    data class SaveError(val cause: Throwable): GroupInputDialogType

    data object AddMoreGroup: GroupInputDialogType
}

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
    val showDialog: GroupInputDialogType = GroupInputDialogType.None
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
}

sealed interface GroupInputUiEffect {

    data object ShowGroupNotFoundAndExit: GroupInputUiEffect

    data class ShowGroupLoadErrorAndExit(val cause: Throwable): GroupInputUiEffect

    data class ShowGroupSaveSuccessful(val exit: Boolean): GroupInputUiEffect
}