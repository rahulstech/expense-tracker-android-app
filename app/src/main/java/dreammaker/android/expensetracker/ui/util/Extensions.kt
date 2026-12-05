package dreammaker.android.expensetracker.ui.util

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.ui.component.HistoryTypeChip
import dreammaker.android.expensetracker.ui.component.TagPill
import dreammaker.android.expensetracker.ui.model.HistoryTypeVisual
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.math.BigDecimal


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

@Composable
fun HistoryType.toVisual(): HistoryTypeVisual {
    return when(this) {
        HistoryType.CREDIT -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.ic_credit),
                label = stringResource(R.string.label_credit),
                color = ExpenseTrackerTheme.appColor.credit,
                onColor = ExpenseTrackerTheme.appColor.onCredit
            )
        }
        HistoryType.DEBIT -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.ic_debit),
                label = stringResource(R.string.label_debit),
                color = ExpenseTrackerTheme.appColor.debit,
                onColor = ExpenseTrackerTheme.appColor.onDebit
            )
        }
        HistoryType.TRANSFER -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.ic_transfer),
                label = stringResource(R.string.label_transfer),
                color = ExpenseTrackerTheme.appColor.transfer,
                onColor = ExpenseTrackerTheme.appColor.onTransfer
            )
        }
        HistoryType.CREDIT_INCOME -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.ic_income),
                label = stringResource(R.string.label_income),
                color = ExpenseTrackerTheme.appColor.credit,
                onColor = ExpenseTrackerTheme.appColor.onCredit
            )
        }
        HistoryType.DEBIT_EXPENSE -> {
            HistoryTypeVisual(
                icon = painterResource(R.drawable.ic_expense),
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
fun HistoryType.Pill() {
    val visual = toVisual()
    TagPill(
        text = visual.label,
        textStyle = MaterialTheme.typography.bodyLarge,
        icon = {
            Icon(
                visual.icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        },
        containerColor = visual.color,
        contentColor = visual.onColor,
    )
}


@Composable
fun Group.Pill() {
    TagPill(
        text = name,
        textStyle = MaterialTheme.typography.bodyLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
fun LazyListState.isScrollingUp(): Boolean {
    var previousIndex by remember(this) { mutableIntStateOf(firstVisibleItemIndex) }
    var previousScrollOffset by remember(this) { mutableIntStateOf(firstVisibleItemScrollOffset) }

    return remember(this) {
        derivedStateOf {
            when {
                firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset == 0 -> {
                    true // Always show at top
                }

                previousIndex != firstVisibleItemIndex -> {
                    previousIndex > firstVisibleItemIndex
                }

                else -> {
                    previousScrollOffset >= firstVisibleItemScrollOffset
                }
            }.also {
                previousIndex = firstVisibleItemIndex
                previousScrollOffset = firstVisibleItemScrollOffset
            }
        }
    }.value
}