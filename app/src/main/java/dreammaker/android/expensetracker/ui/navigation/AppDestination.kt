package dreammaker.android.expensetracker.ui.navigation

import kotlinx.serialization.Serializable


sealed interface AppDestination {

    @Serializable
    data object Home: AppDestination

    @Serializable
    data object AddAccount: AppDestination

    @Serializable
    data class EditAccount(val accountId: Long): AppDestination

    @Serializable
    data object AccountList: AppDestination

    @Serializable
    data class ViewAccount(val accountId: Long): AppDestination

    @Serializable
    data object AddGroup: AppDestination

    @Serializable
    data class EditGroup(val groupId: Long): AppDestination

    @Serializable
    data object GroupList: AppDestination

    @Serializable
    data class ViewGroup(val groupId: Long): AppDestination



    @Serializable
    class HistoryInput(
        val mode: Mode,
        val type: Type
    ): AppDestination {

        companion object {

            fun add(type: Type): HistoryInput {
                return HistoryInput(mode = Mode.Add(), type = type)
            }

            fun addForAccount(accountId: Long, type: Type): HistoryInput {
                return HistoryInput(mode = Mode.Add(accountId = accountId), type = type)
            }

            fun addForGroup(groupId: Long, type: Type): HistoryInput {
                return HistoryInput(mode = Mode.Add(groupId = groupId), type = type)
            }

            fun edit(historyId: Long, type: Type): HistoryInput {
                return HistoryInput(mode = Mode.Edit(historyId), type = type)
            }

        }

        @Serializable
        enum class Type {
            CREDIT_DEBIT,
            TRANSFER,
            INCOME_EXPENSE,
        }

        @Serializable
        sealed interface Mode {

            @Serializable
            data class Add(val accountId: Long? = null, val groupId: Long? = null): Mode

            @Serializable
            data class Edit(val historyId: Long): Mode
        }
    }


    @Serializable
    data class HistoryList(val mode: Mode): AppDestination {

        companion object {

            fun ofAccount(id: Long): HistoryList = HistoryList(Mode.Account(id))

            fun ofGroup(id: Long): HistoryList = HistoryList(Mode.Group(id))

            fun ofIncomeExpense(): HistoryList = HistoryList(Mode.IncomeExpense)

        }

        @Serializable
        sealed interface Mode {

            @Serializable
            data class Account(val id: Long): Mode

            @Serializable
            data class Group(val id: Long): Mode

            @Serializable
            data object IncomeExpense: Mode
        }

    }

    @Serializable
    data class ViewHistoryDetails(val historyId: Long): AppDestination
}