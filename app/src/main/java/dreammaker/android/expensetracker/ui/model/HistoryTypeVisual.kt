package dreammaker.android.expensetracker.ui.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter

@Immutable
data class HistoryTypeVisual(
    val icon: Painter,
    val label: String,
    val color: Color,
    val onColor: Color,
)