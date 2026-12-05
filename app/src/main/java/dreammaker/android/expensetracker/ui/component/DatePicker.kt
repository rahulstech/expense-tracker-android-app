package dreammaker.android.expensetracker.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.DropdownAnchor
import dreammaker.android.expensetracker.core.ui.component.DropdownSelector
import dreammaker.android.expensetracker.core.ui.component.DropdownSelectorItem
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePicker(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.label_date),
    minDate: LocalDate = LocalDate.now().minusYears(30).withMonth(1).withDayOfMonth(1),
    maxDate: LocalDate = LocalDate.now().plusYears(20).withMonth(12).withDayOfMonth(31)
) {

    val daysInMonth = remember(selectedDate.month, selectedDate.year) {
        val firstDayOfMonth = selectedDate.withDayOfMonth(1)
        (0 until selectedDate.lengthOfMonth()).map { firstDayOfMonth.plusDays(it.toLong()) }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(selectedDate) {
        val index = selectedDate.dayOfMonth - 1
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

            Spacer(modifier = Modifier.width(8.dp))

            DropdownSelector(
                items = Month.entries.toList(),
                onChange = { month ->
                    val newDate = try {
                        selectedDate.withMonth(month.value)
                    } catch (_: Exception) {
                        selectedDate.withMonth(month.value)
                            .withDayOfMonth(selectedDate.withMonth(month.value).lengthOfMonth())
                    }
                    onDateSelected(clampDate(newDate, minDate, maxDate))
                },
                anchor = { expanded, onToggle ->
                    DropdownAnchor(
                        selectedDate.month.getDisplayName(TextStyle.FULL, Locale.getDefault()),
                        expanded = expanded,
                        onClick = onToggle
                    )
                },
                item = { month ->
                    DropdownSelectorItem(
                        month.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                        selectedDate.month == month
                    )
                },
            )

            Spacer(modifier = Modifier.width(8.dp))

            DropdownSelector(
                items = (minDate.year..maxDate.year).toList(),
                onChange = { year ->
                    val newDate = try {
                        selectedDate.withYear(year)
                    } catch (_: Exception) {
                        selectedDate.withYear(year)
                            .withDayOfMonth(selectedDate.withYear(year).lengthOfMonth())
                    }
                    onDateSelected(clampDate(newDate, minDate, maxDate))
                },
                anchor = { expanded, onToggle ->
                    DropdownAnchor(
                        selectedDate.year.toString(),
                        expanded = expanded,
                        onClick = onToggle
                    )
                },
                item = { year ->
                    DropdownSelectorItem(
                        year.toString(),
                        selectedDate.year == year
                    )
                },
            )
        }

        // Added a fixed height to LazyRow to support intrinsic measurements if the parent
        // requires them (fixes "intrinsic measurements of Sub composeLayout" error).
        // DateChip height (60dp) + vertical content padding (4dp * 2) = 68dp.
        LazyRow(
            state = listState,
            modifier = Modifier.height(68.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(daysInMonth) { date ->
                val isSelected = date == selectedDate
                DateChip(
                    date = date,
                    isSelected = isSelected,
                    onClick = { onDateSelected(date) }
                )
            }
        }
    }
}



private fun clampDate(date: LocalDate, min: LocalDate, max: LocalDate): LocalDate {
    return if (date.isBefore(min)) min else if (date.isAfter(max)) max else date
}

@Composable
private fun DateChip(
    date: LocalDate,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    CalenderItemChip(
        isSelected = isSelected,
        onClick = onClick
    ) {
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@PreviewLightDark
@Composable
fun DatePickerPreview() {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    ExpenseTrackerTheme {
        Surface(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            DatePicker(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it },
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
