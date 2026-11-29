package dreammaker.android.expensetracker.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.domain.AccountRepository
import rahulstech.android.expensetracker.domain.GroupRepository
import rahulstech.android.expensetracker.domain.HistoryRepository
import java.math.BigDecimal
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val accountRepo: AccountRepository,
    private val groupRepo: GroupRepository,
    private val historyRepo: HistoryRepository
) : ViewModel() {

    companion object {
        private val TAG = HomeViewModel::class.simpleName
    }

    private val _uiState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadTotalAccountBalance()
        loadRecentAccounts()
        loadRecentGroups()
        loadIncomeExpense()
    }

    fun changeIncomeExpenseDateRange(value: IncomeExpenseDateRange) {
        _uiState.update {
            it.copy(incomeExpenseDateRange = value)
        }
        loadIncomeExpense()
    }

    private fun loadTotalAccountBalance() {
        viewModelScope.launch {
            accountRepo.getTotalBalanceOfAllAccount()
                .onStart {
                    _uiState.update {
                        it.copy(isBalanceLoading = true)
                    }
                }
                .catch { cause ->
                    Log.e(TAG, "total account balance loading error", cause)
                    _uiState.update {
                        it.copy(isBalanceLoading = false, totalAccountBalance = BigDecimal.ZERO)
                    }
                }
                .onEach {
                    _uiState.update {
                        it.copy(isBalanceLoading = true)
                    }
                    delay(1000)
                }
                .collectLatest { totalAccountBalance ->
                    _uiState.update {
                        it.copy(isBalanceLoading = false, totalAccountBalance = totalAccountBalance)
                    }
                }
        }
    }

    private fun loadRecentAccounts() {
        viewModelScope.launch {
            accountRepo.getFrequentlyUsedAccounts(3)
                .onStart {
                    _uiState.update {
                        it.copy(isAccountsLoading = true)
                    }
                }
                .catch { cause ->
                    Log.e(TAG, "recent accounts loading error", cause)
                    _uiState.update {
                        it.copy(isAccountsLoading = false, accounts = emptyList())
                    }
                }
                .onEach {
                    _uiState.update {
                        it.copy(isAccountsLoading = true)
                    }
                    delay(1000)
                }
                .collectLatest { accounts ->
                    _uiState.update {
                        it.copy(isAccountsLoading = false, accounts = accounts)
                    }
                }
        }

    }

    private fun loadRecentGroups() {
        viewModelScope.launch {
            groupRepo.getFrequentlyUsedGroups(3)
                .onStart {
                    _uiState.update {
                        it.copy(isGroupsLoading = true)
                    }
                }
                .catch { cause ->
                    Log.e(TAG, "recent groups loading error", cause)
                    _uiState.update {
                        it.copy(isGroupsLoading = false, groups = emptyList())
                    }
                }
                .onEach {
                    _uiState.update {
                        it.copy(isGroupsLoading = true)
                    }
                    delay(1000)
                }
                .collectLatest { groups ->
                    _uiState.update {
                        it.copy(isGroupsLoading = false, groups = groups)
                    }
                }
        }
    }

    private fun loadIncomeExpense() {
        viewModelScope.launch {
            val dates = _uiState.value.incomeExpenseDateRange.getDates()
            historyRepo.getTotalIncomeExpense(start = dates.first, end = dates.second)
                .onEach {
                    _uiState.update {
                        it.copy(isIncomeExpenseLoading = true)
                    }
                    delay(900)
                }
                .collectLatest { totalIncomeExpense ->
                    _uiState.update {
                        it.copy(
                            isIncomeExpenseLoading = false,
                            totalIncomeExpense = totalIncomeExpense
                        )
                    }
                }
        }
    }
}
