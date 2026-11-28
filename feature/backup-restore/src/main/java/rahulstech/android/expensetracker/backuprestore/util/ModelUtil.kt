package rahulstech.android.expensetracker.backuprestore.util

import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.math.BigDecimal
import java.time.LocalDate


data class HistoryData(
    val id: Long,
    val type: HistoryType,
    val amount: Double,
    val date: LocalDate,
    val primaryAccountId: Long? = null,
    val secondaryAccountId: Long? = null,
    val groupId: Long? = null,
    val note: String? = null,
) {
    fun toHistory(): History {
        return History(
            id = id,
            date = date,
            amount = BigDecimal.ZERO,
            primaryAccountId = primaryAccountId,
            secondaryAccountId = secondaryAccountId,
            groupId = groupId,
            note = note,
            type = type,

            )
    }
}

fun History.toHistoryData(): HistoryData = HistoryData(
    id = id,
    date = date,
    type = type,
    amount = 0.0,
    primaryAccountId = primaryAccountId,
    secondaryAccountId = secondaryAccountId,
    groupId = groupId,
    note = note
)
