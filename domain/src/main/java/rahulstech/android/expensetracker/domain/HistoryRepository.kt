package rahulstech.android.expensetracker.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryTotalIncomeTotalExpense
import rahulstech.android.expensetracker.domain.model.HistoryTypeTotal
import java.time.YearMonth

interface HistoryRepository {

    suspend fun createHistory(history: History): History

    fun getHistoryById(id: Long): Flow<History?>

    fun getPagedHistories(params: HistoryFilterParameters): Flow<PagingData<History>>

    fun getHistoryTypeTotals(params: HistoryFilterParameters): Flow<List<HistoryTypeTotal>>

    fun getTotalIncomeExpense(start: YearMonth, end: YearMonth): Flow<HistoryTotalIncomeTotalExpense>

    suspend fun editHistory(history: History): Boolean

    suspend fun removeHistory(id: Long, reset: Boolean = true)

    suspend fun removeMultipleHistories(ids: List<Long>, reset: Boolean = true)
}
