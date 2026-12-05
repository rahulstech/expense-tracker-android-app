package rahulstech.android.expensetracker.domain.model

import dreammaker.android.expensetracker.database.model.HistoryEntity
import java.math.BigDecimal
import java.time.LocalDate

data class History(
    val id: Long,
    val date: LocalDate,
    val type: HistoryType,
    val amount: BigDecimal,
    val primaryAccountId: Long? = null,
    val secondaryAccountId: Long? = null,
    val groupId: Long? = null,
    val note: String? = null,
    val primaryAccount: Account? = null,
    val secondaryAccount: Account? = null,
    val group: Group? = null
) {
    internal fun toHistoryEntity(): HistoryEntity =
        HistoryEntity(id,type.name,primaryAccountId,secondaryAccountId,groupId,amount,date,note)
}

