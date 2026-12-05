
package dreammaker.android.expensetracker.ui.history.historieslist

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import dreammaker.android.expensetracker.ui.model.HistoryListItem
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.ui.navigation.HistoryListViewModeNavType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.domain.HistoryFilterParameters
import rahulstech.android.expensetracker.domain.HistoryRepository
import rahulstech.android.expensetracker.domain.model.HistoryType
import rahulstech.android.expensetracker.domain.model.HistoryTypeTotal
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import javax.inject.Inject
import kotlin.reflect.typeOf

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryListViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val historyRepo: HistoryRepository
): ViewModel() {

    companion object {
        private val TAG = HistoryListViewModel::class.simpleName
    }

    private val route = savedState.toRoute<AppDestination.HistoryList>(
        typeMap = mapOf(typeOf<AppDestination.HistoryList.Mode>() to HistoryListViewModeNavType)
    )

    private val _uiState = MutableStateFlow(
        HistoryListUiState(
            listMode = route.mode,
            dateChooserResult = when(route.mode) {
                is AppDestination.HistoryList.Mode.IncomeExpense -> DateChooserResult.Year(Year.now().value, false)
                else -> DateChooserResult.Month(YearMonth.now())
            },
            selectedTypes = when(route.mode) {
                is AppDestination.HistoryList.Mode.IncomeExpense -> setOf(HistoryType.CREDIT_INCOME, HistoryType.DEBIT_EXPENSE)
                else -> HistoryType.entries.toSet()
            }
        )
    )

    val uiState: StateFlow<HistoryListUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<HistoryListUiEffect>(Channel.BUFFERED)

    val uiEffect: Flow<HistoryListUiEffect> = _uiEffect.receiveAsFlow()

    val histories: Flow<PagingData<HistoryListItem>> =
        _uiState
            .map { it.getHistoryFilterParameter() }
            .distinctUntilChanged()
            .flatMapLatest(::buildHistoriesPagedFlow)
            .cachedIn(viewModelScope)

    val summary: StateFlow<List<HistoryTypeTotal>> =
        _uiState
            .map { it.getHistoryFilterParameter() }
            .distinctUntilChanged()
            .flatMapLatest(::buildTypeTotalsFlow)
            .stateIn(
                viewModelScope,
            SharingStarted.Lazily,
            emptyList()
            )

    fun handleUiEvent(event: HistoryListUiEvent) {
        when(event) {
            is HistoryListUiEvent.SortOrderChange -> {
                _uiState.update {
                    it.copy(sortBy = event.sortBy)
                }
            }

            is HistoryListUiEvent.ShowDateChooser -> {
                _uiState.update {
                    it.copy(showDateChooser = true)
                }
            }

            is HistoryListUiEvent.DismissDateChooser -> {
                _uiState.update {
                    it.copy(showDateChooser = false)
                }
            }

            is HistoryListUiEvent.DateRangeChange -> {
                _uiState.update {
                    it.copy(showDateChooser = false, dateChooserResult = event.result)
                }
            }

            is HistoryListUiEvent.ToggleHistoryTypeSelection -> {
                _uiState.update {
                    it.toggleTypeSelection(event.type)
                }
            }

            is HistoryListUiEvent.ToggleHistorySelection -> {
                _uiState.update {
                    it.toggleSelection(event.history.id)
                }
            }

            is HistoryListUiEvent.ExitHistorySelection -> {
                _uiState.update {
                    it.copy(
                        isSelecting = false,
                        selections = emptySet()
                    )
                }
            }

            is HistoryListUiEvent.DeleteHistories -> {
                _uiState.update {
                    it.copy(
                        showDialog = UiDialog.ConfirmDelete(it.selections.size)
                    )
                }
            }

            is HistoryListUiEvent.ConfirmDeleteHistories -> {
                deleteHistoriesById(_uiState.value.selections.toList(), event.reverse)
            }

            is HistoryListUiEvent.DismissDialog -> {
                _uiState.update {
                    it.copy(showDialog = UiDialog.None)
                }
            }
        }
    }

    private fun deleteHistoriesById(ids: List<Long>, reverse: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                it.copy(
                    isDeleting = true,
                    showDialog = UiDialog.PendingDelete
                )
            }

            try {
                historyRepo.removeMultipleHistories(ids,reverse)
                _uiState.update {
                    it.copy(
                        isSelecting = false,
                        selections = emptySet(),
                        isDeleting = false,
                        showDialog = UiDialog.None
                    )
                }
                _uiEffect.send(HistoryListUiEffect.ShowDeleteSuccessful)
            }
            catch (ex: CancellationException) {
                throw  ex
            }
            catch (cause: Exception) {
                Log.e(TAG, "fail to delete multiple histories", cause)
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        showDialog = UiDialog.DeleteError(cause)
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun buildHistoriesPagedFlow(params: HistoryFilterParameters): Flow<PagingData<HistoryListItem>> {
        Log.d(TAG, "buildHistoriesPagedFlow: params=$params")
        return historyRepo.getPagedHistories(params)
            .map{ pagingData ->
                pagingData.map { data ->
                    HistoryListItem.Item(data)
                }
            }
            .map(::insertHistoryDateSeparators)
    }

    private fun insertHistoryDateSeparators(pagingData: PagingData<HistoryListItem.Item>): PagingData<HistoryListItem> {
        return pagingData.insertSeparators { before, after ->

            val previous = before?.data
            val current = after?.data

            if (current != null &&
                (previous == null || previous.date != current.date)
            ) {
                HistoryListItem.Header(
                    LocalDate.from(current.date)
                )
            } else {
                null
            }
        }
    }

    private fun buildTypeTotalsFlow(params: HistoryFilterParameters): Flow<List<HistoryTypeTotal>> =
        historyRepo.getHistoryTypeTotals(params)
}