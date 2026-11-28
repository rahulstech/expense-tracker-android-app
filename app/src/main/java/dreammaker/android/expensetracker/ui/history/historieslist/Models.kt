package dreammaker.android.expensetracker.ui.history.historieslist

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.util.toCurrencyString
import rahulstech.android.expensetracker.domain.HistoryFilterParameters
import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryType
import rahulstech.android.expensetracker.domain.model.HistoryTypeTotal
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Immutable
enum class SortOrder(@field:StringRes val label: Int) {
    OLDEST_DATE_FIRST(R.string.label_sort_old_first),

    NEWEST_DATE_FIRST(R.string.label_sort_new_first)
}


@Immutable
data class HistoryListUiState(
    val viewMode: AppDestination.HistoryList.Mode,
    val sortBy: SortOrder = SortOrder.NEWEST_DATE_FIRST,
    val showDateChooser: Boolean = false,
    val dateChooserResult: DateChooserResult = DateChooserResult.Month(YearMonth.now()),
    val selectedTypes: Set<HistoryType> = HistoryType.entries.toSet(),
    val isSelecting: Boolean = false,
    val selections: Set<Long> = emptySet(),
    val isDeleting: Boolean = false,
    val showDialog: HistoryListDialog = HistoryListDialog.None,
) {

    fun getHistoryFilterParameter(): HistoryFilterParameters = HistoryFilterParameters().apply {
        sortOldestFirst = sortBy == SortOrder.OLDEST_DATE_FIRST
        dateStart = dateChooserResult.rangeStart
        dateEnd = dateChooserResult.rangeEnd
        types = selectedTypes.toList()
        when(viewMode) {
            is AppDestination.HistoryList.Mode.Account -> {
                accountIds = listOf(viewMode.id)
            }
            is AppDestination.HistoryList.Mode.Group -> {
                groupIds = listOf(viewMode.id)
            }
            is AppDestination.HistoryList.Mode.IncomeExpense -> {}
        }
    }

    fun isSelected(id: Long): Boolean = id in selections

    fun toggleSelection(id: Long): HistoryListUiState {
        val newSelections = if (id in selections) {
            selections - id
        }
        else {
            selections + id
        }
        return copy(isSelecting = true, selections = newSelections)
    }

    fun toggleTypeSelection(type: HistoryType): HistoryListUiState {
        val newSelectedTypes = if (type in selectedTypes) {
            selectedTypes - type
        }else {
            selectedTypes + type
        }
        return copy(selectedTypes = newSelectedTypes)
    }
}


sealed interface HistoryListDialog {

    data object None: HistoryListDialog

    data class ConfirmDelete(val size: Int): HistoryListDialog

    data object PendingDelete: HistoryListDialog

    data class DeleteError(val cause: Throwable): HistoryListDialog
}


sealed interface HistoryListUiEvent {

    data class SortOrderChange(val sortBy: SortOrder): HistoryListUiEvent

    data class DateRangeChange(val result: DateChooserResult): HistoryListUiEvent

    data object ShowDateChooser: HistoryListUiEvent

    data object DismissDateChooser: HistoryListUiEvent

    data class ToggleHistoryTypeSelection(val type: HistoryType): HistoryListUiEvent

    data object ExitHistorySelection: HistoryListUiEvent

    data class ToggleHistorySelection(val history: History): HistoryListUiEvent

    data object DeleteHistories: HistoryListUiEvent

    data class ConfirmDeleteHistories(val reverse: Boolean = false): HistoryListUiEvent

    data object DismissDialog: HistoryListUiEvent
}

sealed interface HistoryListUiEffect {

    data object ShowDeleteSuccessful: HistoryListUiEffect
}


@Immutable
enum class DateChoice(@param:StringRes val label: Int) {

    Date(R.string.label_date_choice_date),

    Month(R.string.label_date_choice_month),

    Year(R.string.label_date_choice_year),

    Custom(R.string.label_date_choice_custom),
}


@Immutable
sealed class DateChooserResult(
    val rangeStart: LocalDate,
    val rangeEnd: LocalDate,
    val dateChoice: DateChoice
) {

    abstract fun getLabel(): String

    data class Date(val date: LocalDate): DateChooserResult(date,date, DateChoice.Date) {

        companion object {
            private val FORMAT = DateTimeFormatter.ofPattern("EEE dd-MMM-yyyy")
        }

        override fun getLabel(): String {
            return date.format(FORMAT)
        }
    }

    data class Month(
        val month: YearMonth
    ): DateChooserResult(month.atDay(1), month.atEndOfMonth(), DateChoice.Month) {

        companion object {
            private val FORMAT = DateTimeFormatter.ofPattern("MMM-yyyy")
        }

        override fun getLabel(): String {
            return month.format(FORMAT)
        }
    }

    data class Year(
        val year: Int,
        val isFinancialYear: Boolean = false
    ):  DateChooserResult(
        getRangeStart(year,isFinancialYear),
        getRangeEnd(year,isFinancialYear),
        DateChoice.Year
    ) {
        companion object {

            private fun getRangeStart(year: Int, isFinancialYear: Boolean): LocalDate =
                if (isFinancialYear) {
                    LocalDate.of(year-1,4,1)
                } else {
                    LocalDate.of(year,1,1)
                }

            private fun getRangeEnd(year: Int, isFinancialYear: Boolean): LocalDate =
                if (isFinancialYear) {
                    LocalDate.of(year,3,31)
                } else {
                    LocalDate.of(year,12,31)
                }
        }

        override fun getLabel(): String {
            return if (isFinancialYear) {
                "FY ${year-1}-${year%100}"
            }
            else {
                "Year $year"
            }
        }
    }

    data class Custom(
        val start: LocalDate,
        val end: LocalDate
    ): DateChooserResult(start,end, DateChoice.Custom) {
        companion object {
            private val FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        }

        override fun getLabel(): String {
            return "${start.format(FORMAT)} - ${end.format(FORMAT)}"
        }
    }
}

data class HistoryListItemVisual(
    val icon: Painter,
    val primaryText: String,
    val secondaryText: String?,
    val color: Color,
    val amountText: String,
    val accountPillText: String?,
    val groupPillText: String?
)

@Immutable
data class FinancialSummary(
    val totalCredit: String = "0.00",
    val totalDebit: String = "0.00",
    val totalIncome: String = "0.00",
    val totalExpense: String = "0.00",
) {
    companion object {
        fun fromHistoryTypeTotals(totals: List<HistoryTypeTotal>): FinancialSummary {
            val map = totals.associateBy { it.type }
            return FinancialSummary(
                totalCredit = "+${(map[HistoryType.CREDIT]?.total ?: BigDecimal.ZERO).toCurrencyString()}",
                totalDebit = "-${(map[HistoryType.DEBIT]?.total ?: BigDecimal.ZERO).toCurrencyString()}",
                totalIncome = "+${(map[HistoryType.CREDIT_INCOME]?.total ?: BigDecimal.ZERO).toCurrencyString()}",
                totalExpense = "-${(map[HistoryType.DEBIT_EXPENSE]?.total ?: BigDecimal.ZERO).toCurrencyString()}"
            )
        }
    }
}