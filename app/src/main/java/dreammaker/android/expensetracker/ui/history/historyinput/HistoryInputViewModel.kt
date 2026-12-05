package dreammaker.android.expensetracker.ui.history.historyinput

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.HistoryInputModeNavType
import dreammaker.android.expensetracker.util.onFirst
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.domain.AccountRepository
import rahulstech.android.expensetracker.domain.GroupRepository
import rahulstech.android.expensetracker.domain.HistoryRepository
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.math.BigDecimal
import javax.inject.Inject
import kotlin.reflect.typeOf

@HiltViewModel
class HistoryInputViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val accountRepo: AccountRepository,
    private val groupRepo: GroupRepository,
    private val historyRepo: HistoryRepository
): ViewModel() {

    companion object {
        private val TAG = HistoryInputViewModel::class.simpleName
    }

    private val route: AppDestination.HistoryInput = savedState.toRoute(
        typeMap = mapOf(
            typeOf<AppDestination.HistoryInput.Mode>() to HistoryInputModeNavType
        )
    )

    val isEditing: Boolean
        get() = route.mode is AppDestination.HistoryInput.Mode.Edit

    private val _uiState = MutableStateFlow(
        HistoryInputUiState(
            inputType = route.type,
            historyType = getInitialHistoryTypeForHistoryInputType(route.type),
            isEditing = isEditing
        )
    )

    val uiState: StateFlow<HistoryInputUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<HistoryInputUiEffect>(Channel.BUFFERED)

    val uiEffect: Flow<HistoryInputUiEffect> = _uiEffect.receiveAsFlow()


    init {
        when(route.mode) {
            is AppDestination.HistoryInput.Mode.Add -> {
                loadAccounts(route.mode.accountId)
                loadGroups(route.mode.groupId)
            }

            is AppDestination.HistoryInput.Mode.Edit -> {
                loadHistoryById(route.mode.historyId)
                loadAccounts()
                loadGroups()

            }
        }
    }

    fun handleUiEvent(event: HistoryInputUiEvent) {
        when(event) {
            is HistoryInputUiEvent.DateChange -> {
                _uiState.update {
                    it.copy(date = event.date)
                }
            }

            is HistoryInputUiEvent.AmountChange -> {
                _uiState.update {
                    it.copy(
                        amount = event.amount,
                        amountError = null
                    )
                }
            }

            is HistoryInputUiEvent.HistoryTypeChange -> {
                _uiState.update {
                    it.copy(historyType = event.type)
                }
            }

            is HistoryInputUiEvent.NoteChange -> {
                _uiState.update {
                    it.copy(note = event.note)
                }
            }

            is HistoryInputUiEvent.SourceAccountChange -> {
                _uiState.update {
                    it.copy(
                        sourceAccount = event.account,
                        sourceAccountError = null
                    )
                }
            }

            is HistoryInputUiEvent.DestinationAccountChange -> {
                _uiState.update {
                    it.copy(
                        destinationAccount = event.account,
                        destinationAccountError = null
                    )
                }
            }

            is HistoryInputUiEvent.GroupChange -> {
                _uiState.update {
                    it.copy(group = event.group)
                }
            }

            is HistoryInputUiEvent.Save -> {
                saveHistory()
            }

            is HistoryInputUiEvent.AddMore -> {
                _uiState.update {
                    it.reset()
                }
            }

            is HistoryInputUiEvent.DismissDialog -> {
                _uiState.update {
                    it.copy(showDialog = UiDialog.None)
                }
            }
        }
    }

    private fun loadHistoryById(id: Long) {
        viewModelScope.launch {
            historyRepo.getHistoryById(id)
                .take(1)
                .collectLatest { loadedHistory ->
                    loadedHistory?.let { history ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                id = history.id,
                                historyType = history.type,
                                date = history.date,
                                note = history.note ?: "",
                                amount = history.amount.toPlainString(),
                                sourceAccount = history.primaryAccount,
                                destinationAccount = history.secondaryAccount,
                                group = history.group
                            )
                        }
                    } ?: _uiEffect.send(HistoryInputUiEffect.ShowNotFoundAndExit)
                }
        }

    }

    private fun loadAccounts(initiallySelectedAccountId: Long? = null) {
        viewModelScope.launch {
            accountRepo.getAllAccounts()
                .onFirst { accounts ->
                    initiallySelectedAccountId?.let { id ->
                        val account = accounts.find { it.id == id }
                        _uiState.update {
                            it.copy(sourceAccount = account)
                        }
                    }
                }
                .collectLatest { accounts ->
                    _uiState.update {
                        it.copy(isAccountLoading = true)
                    }

                    val recentAccounts = accounts.sortedByDescending { it.lastUsed }.take(3)
                    _uiState.update {
                        it.copy(
                            isAccountLoading = false,
                            allAccounts = accounts,
                            recentAccounts = recentAccounts
                        )
                    }
                }
        }

    }

    private fun loadGroups(initiallySelectedGroupId: Long? = null) {
        viewModelScope.launch {
            groupRepo.getAllGroups()
                .onFirst { groups ->
                    initiallySelectedGroupId?.let { id ->
                        val group = groups.find { it.id == id }
                        _uiState.update {
                            it.copy(group=group)
                        }
                    }
                }
                .collectLatest { groups ->
                    _uiState.update {
                        it.copy(isGroupLoading = true)
                    }

                    val recentGroups = groups.sortedByDescending { it.lastUsed }.take(3)
                    _uiState.update {
                        it.copy(
                            isGroupLoading = false,
                            allGroups = groups,
                            recentGroups = recentGroups
                        )
                    }
                }
        }
    }

    private fun getInitialHistoryTypeForHistoryInputType(inputType: AppDestination.HistoryInput.Type): HistoryType {
        return when(inputType) {
            AppDestination.HistoryInput.Type.CREDIT_DEBIT -> HistoryType.DEBIT
            AppDestination.HistoryInput.Type.TRANSFER -> HistoryType.TRANSFER
            AppDestination.HistoryInput.Type.INCOME_EXPENSE -> HistoryType.DEBIT_EXPENSE
        }
    }

    private fun saveHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                it.resetInputErrors()
                    .copy(
                        isSaving = true,
                        showDialog = UiDialog.PendingSave
                    )
            }
            val state = _uiState.value
            val result = validateInput(state)
            if (result == null) {
                val history = state.toHistory()
                try {
                    if (isEditing) {
                        historyRepo.editHistory(history)
                    }
                    else {
                        historyRepo.createHistory(history)
                    }

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showDialog = if (!isEditing) UiDialog.AddMore else UiDialog.None
                        )
                    }
                    _uiEffect.send(HistoryInputUiEffect.ShowSaveSuccessful(isEditing))
                }
                catch (ex: CancellationException) {
                    throw  ex
                }
                catch (cause: Exception) {
                    Log.e(TAG, "history save error", cause)
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showDialog = UiDialog.SaveError(cause)
                        )
                    }
                }
            }
            else {
                _uiState.update {
                    it.resetInputErrors()
                        .copy(
                            isSaving = false,
                            amountError = result.amountError,
                            sourceAccountError = result.sourceAccountError,
                            destinationAccountError = result.destinationAccountError,
                            showDialog = UiDialog.None
                        )
                }
            }
        }
    }

    private fun validateInput(state: HistoryInputUiState): ValidationErrorResult? {
        val amountParsed = state.amount.toBigDecimalOrNull()
        val destAccount = state.destinationAccount
        val amountError = when {
            state.amount.isBlank() -> R.string.error_empty_input
            amountParsed == null -> R.string.error_non_numeric_input
            amountParsed <= BigDecimal.ZERO -> R.string.error_negative_numeric_input
            else -> null
        }
        val sourceAccountError = if (state.sourceAccount == null) R.string.error_empty_input else null
        val destinationAccountError = if (state.historyType == HistoryType.TRANSFER) {
            when {
                destAccount == null -> R.string.error_empty_input
                state.sourceAccount?.id == destAccount.id ->  R.string.error_same_account_money_transfer
                else -> null
            }
        }
        else null

        if (amountError == null && sourceAccountError == null && destinationAccountError == null) {
            return null
        }
        return ValidationErrorResult(amountError,sourceAccountError,destinationAccountError)
    }
}
