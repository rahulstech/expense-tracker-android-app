package dreammaker.android.expensetracker.ui.history.viewhistory

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.domain.HistoryRepository
import javax.inject.Inject

@HiltViewModel
class ViewHistoryViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val historyRepo: HistoryRepository
): ViewModel() {

    companion object {
        private val TAG = ViewHistoryViewModel::class.simpleName
    }

    private val _uiState = MutableStateFlow(ViewHistoryUiState())

    val uiState: StateFlow<ViewHistoryUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<ViewHistoryUiEffect>(Channel.BUFFERED)

    val uiEffect: Flow<ViewHistoryUiEffect> = _uiEffect.receiveAsFlow()


    init {
        val route = savedState.toRoute<AppDestination.ViewHistory>()
        loadHistoryById(route.historyId)
    }

    fun handeUiEvent(event: ViewHistoryUiEvent) {
        when(event) {
            ViewHistoryUiEvent.DeleteHistory -> {
                _uiState.update {
                    it.copy(showDialog = UiDialog.ConfirmDelete())
                }
            }

            ViewHistoryUiEvent.ConfirmDelete -> {
                _uiState.value.history?.let {
                    deleteHistory(it.id)
                }
            }

            ViewHistoryUiEvent.DismissDialog -> {
                _uiState.update {
                    it.copy(showDialog = UiDialog.None)
                }
            }
        }
    }

    private fun loadHistoryById(id: Long) {
        viewModelScope.launch {
            historyRepo.getHistoryById(id)
                .onEach {
                    _uiState.update {
                        it.copy(isLoading = true)
                    }
                    delay(900)
                }
                .collectLatest { loadedHistory ->

                    loadedHistory?.let { history ->
                        _uiState.update {
                            it.copy(isLoading = false, history = history)
                        }
                    } ?: _uiEffect.send(ViewHistoryUiEffect.ShowNotFoundAndExit)
            }
        }
    }

    private fun deleteHistory(id: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isDeleting = true, showDialog = UiDialog.PendingDelete)
            }

            try {
                historyRepo.removeHistory(id, true)
                _uiState.update {
                    it.copy(isDeleting = false, showDialog = UiDialog.None)
                }
                _uiEffect.send(ViewHistoryUiEffect.ShowDeleteSuccessfulAndExit)
            }
            catch (ex: CancellationException) {
                throw  ex
            }
            catch (cause: Exception) {
                Log.e(TAG, "delete history error", cause)
                _uiState.update {
                    it.copy(isDeleting = false, showDialog = UiDialog.DeleteError(cause))
                }
            }
        }
    }
}