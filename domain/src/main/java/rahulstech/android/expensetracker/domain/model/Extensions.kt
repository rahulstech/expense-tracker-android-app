package rahulstech.android.expensetracker.domain.model

import dreammaker.android.expensetracker.database.model.AccountEntity
import dreammaker.android.expensetracker.database.model.AccountIdName
import dreammaker.android.expensetracker.database.model.AccountListModel
import dreammaker.android.expensetracker.database.model.GroupEntity
import dreammaker.android.expensetracker.database.model.GroupIdName
import dreammaker.android.expensetracker.database.model.GroupListModel
import dreammaker.android.expensetracker.database.model.HistoryDetails
import dreammaker.android.expensetracker.database.model.HistoryEntity
import java.math.BigDecimal

fun AccountEntity.toAccount(isDefault: Boolean = false): Account =
    Account(name,balance,id,lastUsed,totalUsed ?: 0, isDefault)

fun AccountIdName.toAccount(): Account = Account(name = name,id = id)

fun AccountListModel.toAccount(): Account = Account(name = name, balance = balance, id = id)


fun GroupEntity.toGroup(): Group = Group(id=id, name=name,balance=balance, lastUsed = lastUsed, totalUsed = totalUsed ?: 0)

fun GroupIdName.toGroup(): Group = Group(name, BigDecimal.ZERO, id)

fun GroupListModel.toGroup(): Group = Group(name,balance,id)

fun HistoryEntity.toHistory(): History  {
    val historyType = HistoryType.valueOf(type)
    return History(
        id = id,
        date = date,
        amount = amount,
        note = note,
        primaryAccountId = primaryAccountId,
        secondaryAccountId = secondaryAccountId,
        groupId = groupId,
        type = historyType,
    )
}

fun HistoryDetails.toHistory(): History {
    val historyType = HistoryType.valueOf(history.type)
    return History(
        id = history.id,
        date = history.date,
        amount = history.amount,
        note = history.note,
        primaryAccountId = history.primaryAccountId,
        secondaryAccountId = history.secondaryAccountId,
        groupId = history.groupId,
        type = historyType,
        primaryAccount = primaryAccount?.toAccount(),
        secondaryAccount = secondaryAccount?.toAccount(),
        group = group?.toGroup()
    )
}