package dreammaker.android.expensetracker.core.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


// ==========================================
// Day App Colors (Light Theme)
// ==========================================

// Credit (Green - Hue ~98°)
val DayColorCredit: Color = Color(0xFF4B7831)
val DayColorOnCredit: Color = Color(0xFFFFFFFF)
val DayColorCreditContainer: Color = Color(0xFFC7EFA9)
val DayColorOnCreditContainer: Color = Color(0xFF122706)

// Debit (Amber - Hue ~30°)
val DayColorDebit: Color = Color(0xFFB86400)
val DayColorOnDebit: Color = Color(0xFFFFFFFF)
val DayColorDebitContainer: Color = Color(0xFFFFDCBE)
val DayColorOnDebitContainer: Color = Color(0xFF381B00)

// Transfer (Violet - Hue ~265°)
val DayColorTransfer: Color = Color(0xFF7842C6)
val DayColorOnTransfer: Color = Color(0xFFFFFFFF)
val DayColorTransferContainer: Color = Color(0xFFECDDFE)
val DayColorOnTransferContainer: Color = Color(0xFF2A0B57)


// ==========================================
// Night App Colors (Dark Theme - on #101419)
// ==========================================

// Credit (Green - Hue ~98°)
val NightColorCredit: Color = Color(0xFFA8D58E)
val NightColorOnCredit: Color = Color(0xFF1D370D)
val NightColorCreditContainer: Color = Color(0xFF31511D)
val NightColorOnCreditContainer: Color = Color(0xFFC7EFA9)

// Debit (Amber - Hue ~30°)
val NightColorDebit: Color = Color(0xFFFFB86C)
val NightColorOnDebit: Color = Color(0xFF472400)
val NightColorDebitContainer: Color = Color(0xFF673700)
val NightColorOnDebitContainer: Color = Color(0xFFFFDCBE)

// Transfer (Violet - Hue ~265°)
val NightColorTransfer: Color = Color(0xFFD8B9FF)
val NightColorOnTransfer: Color = Color(0xFF42177E)
val NightColorTransferContainer: Color = Color(0xFF5B2E9B)
val NightColorOnTransferContainer: Color = Color(0xFFECDDFE)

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