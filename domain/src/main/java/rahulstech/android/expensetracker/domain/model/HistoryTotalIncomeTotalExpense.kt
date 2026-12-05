package rahulstech.android.expensetracker.domain.model

import java.math.BigDecimal

data class HistoryTotalIncomeTotalExpense(
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal
)

data class HistoryTypeTotal (
    val type: HistoryType,
    val total: BigDecimal
)
