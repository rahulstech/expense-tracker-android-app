package dreammaker.android.expensetracker.core.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


// Day Colors
// Day App Colors (Light Theme)

// Credit (Green)
val DayColorCredit: Color = Color(0xFF4B7831)
val DayColorOnCredit: Color = Color(0xFFFFFFFF)
val DayColorCreditContainer: Color = Color(0xFFD4F3C8)
val DayColorOnCreditContainer: Color = Color(0xFF0E2C04)

// Debit (Burnt Orange)
val DayColorDebit: Color = Color(0xFFC05621)
val DayColorOnDebit: Color = Color(0xFFFFFFFF)
val DayColorDebitContainer: Color = Color(0xFFFFDCC7)
val DayColorOnDebitContainer: Color = Color(0xFF3A1400)

// Transfer (Violet)
val DayColorTransfer: Color = Color(0xFF7842C6)
val DayColorOnTransfer: Color = Color(0xFFFFFFFF)
val DayColorTransferContainer: Color = Color(0xFFEADDFF)
val DayColorOnTransferContainer: Color = Color(0xFF280B54)

// Night Colors

val NightColorCredit: Color = Color(0xFF86D97B)
val NightColorOnCredit: Color = Color(0xFF0B3908)
val NightColorCreditContainer: Color = Color(0xFF1B5218)
val NightColorOnCreditContainer: Color = Color(0xFFC6F6BE)

val NightColorDebit: Color = Color(0xFFFFB77C)
val NightColorOnDebit: Color = Color(0xFF4D2600)
val NightColorDebitContainer: Color = Color(0xFF6E3900)
val NightColorOnDebitContainer: Color = Color(0xFFFFDCBE)

val NightColorTransfer: Color = Color(0xFFD0BCFF)
val NightColorOnTransfer: Color = Color(0xFF381E72)
val NightColorTransferContainer: Color = Color(0xFF4F378B)
val NightColorOnTransferContainer: Color = Color(0xFFEADDFF)

data class AppColor(
    val credit: Color = Color.Unspecified,
    val onCredit: Color = Color.Unspecified,
    val creditContainer: Color = Color.Unspecified,
    val onCreditContainer: Color = Color.Unspecified,
    val debit: Color = Color.Unspecified,
    val onDebit: Color = Color.Unspecified,
    val debitContainer: Color = Color.Unspecified,
    val onDebitContainer: Color = Color.Unspecified,
    val transfer: Color = Color.Unspecified,
    val onTransfer: Color = Color.Unspecified,
    val transferContainer: Color = Color.Unspecified,
    val onTransferContainer: Color = Color.Unspecified
)

val lightAppColor = AppColor(
    credit = DayColorCredit,
    onCredit = DayColorOnCredit,
    creditContainer = DayColorCreditContainer,
    onCreditContainer = DayColorOnCreditContainer,
    debit = DayColorDebit,
    onDebit = DayColorOnDebit,
    debitContainer = DayColorDebitContainer,
    onDebitContainer = DayColorOnDebitContainer,
    transfer = DayColorTransfer,
    onTransfer = DayColorOnTransfer,
    transferContainer = DayColorTransferContainer,
    onTransferContainer = DayColorOnTransferContainer
)

val darkAppColor = AppColor(
    credit = NightColorCredit,
    onCredit = NightColorOnCredit,
    creditContainer = NightColorCreditContainer,
    onCreditContainer = NightColorOnCreditContainer,
    debit = NightColorDebit,
    onDebit = NightColorOnDebit,
    debitContainer = NightColorDebitContainer,
    onDebitContainer = NightColorOnDebitContainer,
    transfer = NightColorTransfer,
    onTransfer = NightColorOnTransfer,
    transferContainer = NightColorTransferContainer,
    onTransferContainer = NightColorOnTransferContainer
)

val LocalAppColor = staticCompositionLocalOf { AppColor() }