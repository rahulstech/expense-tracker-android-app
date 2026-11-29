package dreammaker.android.expensetracker.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import rahulstech.android.expensetracker.domain.model.HistoryType


@Immutable
data class HistoryTypeVisual(
    val icon: Painter,
    val label: String,
    val color: Color,
    val onColor: Color,
)

@Composable
fun HistoryType.toVisual(): HistoryTypeVisual {
    return when(this) {
        HistoryType.CREDIT -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.round_south_west),
                label = stringResource(R.string.credit),
                color = ExpenseTrackerTheme.appColor.credit,
                onColor = ExpenseTrackerTheme.appColor.onCredit
            )
        }
        HistoryType.DEBIT -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.round_north_east),
                label = stringResource(R.string.debit),
                color = ExpenseTrackerTheme.appColor.debit,
                onColor = ExpenseTrackerTheme.appColor.onDebit
            )
        }
        HistoryType.TRANSFER -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.round_swap_horiz),
                label = stringResource(R.string.transfer),
                color = ExpenseTrackerTheme.appColor.transfer,
                onColor = ExpenseTrackerTheme.appColor.onTransfer
            )
        }
        HistoryType.CREDIT_INCOME -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.outline_trending_up),
                label = stringResource(R.string.label_income),
                color = ExpenseTrackerTheme.appColor.credit,
                onColor = ExpenseTrackerTheme.appColor.onCredit
            )
        }
        HistoryType.DEBIT_EXPENSE -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.round_shopping_bag),
                label = stringResource(R.string.label_expense),
                color = ExpenseTrackerTheme.appColor.debit,
                onColor = ExpenseTrackerTheme.appColor.onDebit
            )
        }
    }
}

@Composable
fun HistoryType.Chip(
    selected: Boolean,
    onClick: ()-> Unit,
    modifier: Modifier = Modifier,
    labelStyle: TextStyle = LocalTextStyle.current
) {
    val visual = toVisual()
    HistoryTypeChip(
        icon = visual.icon,
        labelText = visual.label,
        selected = selected,
        onClick = onClick,
        labelStyle = labelStyle,
        selectedContainerColor = visual.color,
        selectedContentColor = visual.onColor,
        unselectedContainerColor = Color.Transparent,
        unselectedContentColor = visual.color,
        modifier = modifier
    )
}

@Composable
fun HistoryTypeChip(
    icon: Painter,
    labelText: String,
    selected: Boolean,
    onClick: ()-> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelStyle: TextStyle = MaterialTheme.typography.labelLarge,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
    unselectedContainerColor: Color = Color.Transparent,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    unselectedContentColor: Color = MaterialTheme.colorScheme.primary
) {
    FilterChip(
        modifier = modifier,
        enabled = enabled,
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) selectedContentColor else unselectedContentColor,
                modifier = Modifier.size(20.dp)
            )
        },
        label = {
            Text(
                labelText,
                style = labelStyle,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        shape = MaterialTheme.shapes.extraLarge,
        colors = FilterChipDefaults.filterChipColors(
            labelColor = unselectedContentColor,
            selectedLabelColor = selectedContentColor,
            disabledLabelColor = if (selected) selectedContentColor.copy(alpha = .38f) else unselectedContentColor.copy(alpha = .38f),
            selectedContainerColor = selectedContainerColor,
            containerColor = unselectedContainerColor,
            disabledContainerColor = if (selected) selectedContainerColor.copy(alpha = .38f) else unselectedContainerColor.copy(alpha = .38f)
        ),
        border = BorderStroke(1.dp, selectedContainerColor)
    )
}