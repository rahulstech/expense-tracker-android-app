package dreammaker.android.expensetracker.ui.navigation

import androidx.annotation.StringRes
import dreammaker.android.expensetracker.R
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
            ;

            @get:StringRes
            val addLabelResource: Int get() =
                when(this) {
                    CREDIT_DEBIT -> R.string.label_add_credit_debit
                    TRANSFER -> R.string.label_send_money
                    INCOME_EXPENSE -> R.string.label_add_income_expense
                }

            @get:StringRes
            val editLabelResource: Int get() = R.string.label_edit_history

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

            val availableHistoryInputMode: HistoryInput.Mode

            val availableHistoryInputTypes: List<HistoryInput.Type>


            @Serializable
            data class Account(val id: Long): Mode {

                override val availableHistoryInputTypes: List<HistoryInput.Type> =
                    listOf(HistoryInput.Type.CREDIT_DEBIT, HistoryInput.Type.INCOME_EXPENSE, HistoryInput.Type.TRANSFER)

                override val availableHistoryInputMode: HistoryInput.Mode
                    get() = HistoryInput.Mode.Add(accountId = id)

            }

            @Serializable
            data class Group(val id: Long): Mode {

                override val availableHistoryInputTypes: List<HistoryInput.Type> =
                    listOf(HistoryInput.Type.CREDIT_DEBIT, HistoryInput.Type.INCOME_EXPENSE)

                override val availableHistoryInputMode: HistoryInput.Mode
                    get() = HistoryInput.Mode.Add(groupId = id)
            }

            @Serializable
            data object IncomeExpense: Mode {
                override val availableHistoryInputTypes: List<HistoryInput.Type> =
                    listOf(HistoryInput.Type.INCOME_EXPENSE)

                override val availableHistoryInputMode: HistoryInput.Mode
                    get() = HistoryInput.Mode.Add()

            }
        }
    }

    @Serializable
    data class ViewHistory(val historyId: Long): AppDestination
}