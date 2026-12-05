package dreammaker.android.expensetracker.util

import android.icu.util.Currency
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

fun <T> Flow<T>.onFirst(action: suspend (T)-> Unit): Flow<T> = flow {
    var consumed = false
    collect { value ->
        if (!consumed) {
            action(value)
            consumed = true
        }
        emit(value)
    }
}

fun BigDecimal.toCurrencyString(
    currencyCode: String = "INR",
    textLocale: Locale = Locale.forLanguageTag("en-IN")
): String {
    val bigDecimal = toString().toBigDecimal()
    val currency = Currency.getInstance(currencyCode)
    val formatter = NumberFormat.getNumberInstance(textLocale) as DecimalFormat

    formatter.apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
        isGroupingUsed = true
        roundingMode = RoundingMode.HALF_UP
    }

    val sign = if (bigDecimal.signum() < 0) "-" else ""
    val currencySymbol = currency.getSymbol(textLocale)
    val formattedNumber = formatter.format(bigDecimal.abs())

    return "$sign$currencySymbol$formattedNumber"
}


fun HistoryType.toHistoryInputType(): AppDestination.HistoryInput.Type {
    return when(this) {
        HistoryType.CREDIT, HistoryType.DEBIT -> AppDestination.HistoryInput.Type.CREDIT_DEBIT
        HistoryType.CREDIT_INCOME, HistoryType.DEBIT_EXPENSE -> AppDestination.HistoryInput.Type.INCOME_EXPENSE
        HistoryType.TRANSFER -> AppDestination.HistoryInput.Type.TRANSFER
    }
}