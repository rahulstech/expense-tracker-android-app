package dreammaker.android.expensetracker.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.DropdownAnchor
import dreammaker.android.expensetracker.core.ui.component.DropdownSelector
import dreammaker.android.expensetracker.core.ui.component.DropdownSelectorItem
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthPicker(
    selectedMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.label_month),
    minMonth: YearMonth = YearMonth.now().minusYears(30).withMonth(1),
    maxMonth: YearMonth = YearMonth.now().plusYears(20).withMonth(12)
) {

    val listState = rememberLazyListState()

    LaunchedEffect(selectedMonth) {
        val index = selectedMonth.month.value - 1
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            DropdownSelector(
                items = (minMonth.year..maxMonth.year).toList(),
                onChange = { year ->
                    val newMonth = selectedMonth.withYear(year)
                    onMonthSelected(clampMonth(newMonth, minMonth, maxMonth))
                },
                anchor = { expanded, onToggle ->
                    DropdownAnchor(
                        selectedMonth.year.toString(),
                        expanded = expanded,
                        onClick = onToggle
                    )
                },
                item = { year ->
                    DropdownSelectorItem(
                        year.toString(),
                        selectedMonth.year == year
                    )
                }
            )
        }



        LazyRow(
            state = listState,
            modifier = Modifier.height(68.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(Month.entries) { month ->
                MonthChip(
                    month,
                    isSelected = selectedMonth.month == month,
                    onClick = { onMonthSelected(selectedMonth.withMonth(month.value)) }
                )
            }
        }
    }
}

private fun clampMonth(month: YearMonth, min: YearMonth, max: YearMonth): YearMonth {
    return if (month.isBefore(min)) min else if (month.isAfter(max)) max else month
}

@Composable
private fun MonthChip(
    month: Month,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    CalenderItemChip(
        isSelected = isSelected,
        onClick = onClick
    ) {
        Text(
            text = month.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
            style = MaterialTheme.typography.bodyLarge,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@PreviewLightDark
@Composable
fun MonthPickerPreview() {
    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    ExpenseTrackerTheme {
        Surface(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            MonthPicker(
                selectedMonth = selectedMonth,
                onMonthSelected = { selectedMonth = it },
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
