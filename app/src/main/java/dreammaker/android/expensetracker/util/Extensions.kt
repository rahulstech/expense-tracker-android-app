package dreammaker.android.expensetracker.util

import android.icu.util.Currency
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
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

@Composable
fun BigDecimal.getTextColor(): Color {
    return if (this < BigDecimal.ZERO) {
        ExpenseTrackerTheme.appColor.debit
    }
    else if (this > BigDecimal.ZERO) {
        ExpenseTrackerTheme.appColor.credit
    }
    else {
        LocalTextStyle.current.color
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

fun String.isNumber(): Boolean =
    this.matches(Regex("(-)?\\d+(\\.\\d+)?"))