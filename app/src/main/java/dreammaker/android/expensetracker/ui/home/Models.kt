package dreammaker.android.expensetracker.ui.home

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import dreammaker.android.expensetracker.R
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.HistoryTotalIncomeTotalExpense
import java.math.BigDecimal
import java.time.LocalDate
import java.time.Month
import java.time.temporal.TemporalAdjusters

@Immutable
data class HomeUiState(
    val isBalanceLoading: Boolean = false,
    val totalAccountBalance: BigDecimal = BigDecimal.ZERO,
    val isIncomeExpenseLoading: Boolean = false,
    val incomeExpenseDateRange: IncomeExpenseDateRange = IncomeExpenseDateRange.THIS_MONTH,
    val totalIncomeExpense: HistoryTotalIncomeTotalExpense = HistoryTotalIncomeTotalExpense(BigDecimal.ZERO, BigDecimal.ZERO),
    val isAccountsLoading: Boolean = false,
    val accounts: List<Account> = emptyList(),
    val isGroupsLoading: Boolean = false,
    val groups: List<Group> = emptyList()
)

enum class IncomeExpenseDateRange(@field:StringRes val label: Int) {
    THIS_MONTH(R.string.label_this_month),
    LAST_MONTH(R.string.label_last_month),
    THIS_QUARTER(R.string.label_this_quarter),
    THIS_YEAR(R.string.label_this_year),
    THIS_FY(R.string.label_this_financial_year)
    ;

    fun getDates(): Pair<LocalDate, LocalDate> {
        val today = LocalDate.now()
        return when (this) {
            THIS_MONTH -> {
                val start = today.withDayOfMonth(1)
                val end = today.with(TemporalAdjusters.lastDayOfMonth())
                start to end
            }

            LAST_MONTH -> {
                val lastMonth = today.minusMonths(1)
                val start = lastMonth.withDayOfMonth(1)
                val end = lastMonth.with(TemporalAdjusters.lastDayOfMonth())
                start to end
            }

            THIS_QUARTER -> {
                val firstMonth = today.month.firstMonthOfQuarter()
                val start = LocalDate.of(today.year, firstMonth, 1)
                val end = start.plusMonths(2).with(TemporalAdjusters.lastDayOfMonth())
                start to end
            }

            THIS_YEAR -> {
                val start = LocalDate.of(today.year, Month.JANUARY, 1)
                val end = LocalDate.of(today.year, Month.DECEMBER, 31)
                start to end
            }

            THIS_FY -> {
                val fyStartYear = if (today.monthValue >= Month.APRIL.value) {
                    today.year
                } else {
                    today.year - 1
                }
                val start = LocalDate.of(fyStartYear, Month.APRIL, 1)
                val end = LocalDate.of(fyStartYear + 1, Month.MARCH, 31)
                start to end
            }
        }
    }
}

