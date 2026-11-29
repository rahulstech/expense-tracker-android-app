package dreammaker.android.expensetracker.ui.history.historieslist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.helper.shimmer
import dreammaker.android.expensetracker.ui.component.DatePicker
import dreammaker.android.expensetracker.ui.component.MonthPicker
import dreammaker.android.expensetracker.ui.component.toVisual
import dreammaker.android.expensetracker.ui.model.HistoryListItem
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import dreammaker.android.expensetracker.util.toCurrencyString
import rahulstech.android.expensetracker.domain.model.History
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.time.LocalDate
import java.time.MonthDay
import java.time.Year
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val FORMAT_WITHOUT_YEAR = DateTimeFormatter.ofPattern("MMM dd")
private val FORMAT_WITH_YEAR = DateTimeFormatter.ofPattern("MMM dd, yyyy")

@Composable
fun HistoryListHeaderComponent(
    header: HistoryListItem.Header,
    modifier: Modifier = Modifier,
) {
    val date = header.data
    val today = LocalDate.now()
    val dateLabel = when {
        date == today -> "${stringResource(R.string.label_today)}, ${date.format(FORMAT_WITHOUT_YEAR)}"
        date == today.minusDays(1) -> "${stringResource(R.string.label_yesterday)}, ${date.format(FORMAT_WITHOUT_YEAR)}"
        date.year == today.year -> date.format(FORMAT_WITHOUT_YEAR)
        else -> date.format(FORMAT_WITH_YEAR)
    }

    Row(
        modifier = modifier.fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dateLabel.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryListItemComponent(
    history: History,
    selected: Boolean,
    onClick: (History) -> Unit,
    onLongClick: (History)-> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val visual = resolveHistoryListItemVisual(history)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .combinedClickable(
                    onClick = { onClick(history) },
                    onLongClick = { onLongClick(history) }
                )
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Leading Icon
            Box(
                modifier = Modifier.size(40.dp)
                    .clip(CircleShape)
                    .background(
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else visual.color.copy(alpha = .3f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                else {
                    Icon(
                        visual.icon,
                        contentDescription = null,
                        tint = visual.color,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 2. Center Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = visual.primaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                visual.secondaryText?.let { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    visual.accountPillText?.let { text ->
                        TagPill(
                            text = text,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    visual.groupPillText?.let { text ->
                        TagPill(
                            text = text,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 3. Trailing Amount
            Text(
                text = visual.amountText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.SemiBold,
                color = visual.color,
                maxLines = 1
            )
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 68.dp, end = 16.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
        }
    }
}



@Composable
fun HistoryListPlaceholderComponent(
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Leading Icon
            Box(
                modifier = Modifier.size(40.dp)
                    .clip(CircleShape)
                    .shimmer(),
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 2. Center Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(.8f)
                        .height(24.dp)
                        .shimmer()
                )

                Box(
                    modifier = Modifier.size(width = 84.dp, height = 12.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .shimmer()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 3. Trailing Amount
            Box(
                modifier = Modifier.size(height = 16.dp, width = 200.dp).shimmer()
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 68.dp, end = 16.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun resolveHistoryListItemVisual(history: History): HistoryListItemVisual {
    val typeVisual = history.type.toVisual()

    val icon = typeVisual.icon

    val primaryText = when(history.type) {
        HistoryType.TRANSFER -> {
            if (history.primaryAccount != null && history.secondaryAccount  != null) {
                "${history.primaryAccount!!.name} → ${history.secondaryAccount!!.name}"
            }
            else {
                typeVisual.label
            }
        }
        else -> {
            history.note ?: typeVisual.label
        }
    }

    val secondaryText = when(history.type) {
        HistoryType.TRANSFER -> history.note
        else -> null
    }

    val colorContainer = typeVisual.color

    val amountPrefix = when(history.type) {
        HistoryType.CREDIT, HistoryType.CREDIT_INCOME -> "+"
        HistoryType.DEBIT, HistoryType.DEBIT_EXPENSE -> "-"
        HistoryType.TRANSFER -> ""
    }
    val amountText = "$amountPrefix${history.amount.toCurrencyString()}"

    val accountPillText = history.primaryAccount?.name
    val groupPillText = history.group?.name

    return HistoryListItemVisual(
        icon = icon,
        primaryText = primaryText,
        secondaryText = secondaryText,
        color = colorContainer,
        amountText = amountText,
        accountPillText = accountPillText,
        groupPillText = groupPillText
    )
}


@Composable
private fun TagPill(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    Surface(
        color = containerColor.copy(alpha = 0.7f),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateChooserBottomSheet(
    result: DateChooserResult,
    onResult: (DateChooserResult)-> Unit,
    onDismiss: ()-> Unit,
) {

    var dateChoice by remember { mutableStateOf(result.dateChoice) }
    var chooserResult by remember { mutableStateOf(result) }

    ModalBottomSheet(
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }

                Spacer(modifier = Modifier.width(8.dp))

                TextButton(onClick = { onResult(chooserResult)  }) {
                    Text(stringResource(R.string.ok))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DateChoice.entries.forEach { choice ->
                    InputChip(
                        label = {
                            Text(
                                stringResource(choice.label),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        selected = dateChoice == choice,
                        onClick = {
                            dateChoice = choice
                            chooserResult = when(choice) {
                                DateChoice.Date -> DateChooserResult.Date(LocalDate.now())
                                DateChoice.Month -> {
                                    DateChooserResult.Month(YearMonth.now())
                                }
                                DateChoice.Year -> {
                                    DateChooserResult.Year(Year.now().value)
                                }
                                DateChoice.Custom -> {
                                    DateChooserResult.Custom(
                                        Year.now().atDay(1),
                                        Year.now().atMonthDay(MonthDay.of(12,31))
                                    )
                                }
                            }
                        },
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = InputChipDefaults.inputChipColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            labelColor = MaterialTheme.colorScheme.onBackground,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }


            Spacer(modifier = Modifier.height(24.dp))

            when(dateChoice) {
                DateChoice.Date -> {

                    DatePicker(
                        selectedDate = (chooserResult as DateChooserResult.Date).date,
                        onDateSelected = {
                            chooserResult = DateChooserResult.Date(it)
                        }
                    )
                }

                DateChoice.Month -> {
                    MonthPicker(
                        selectedMonth = (chooserResult as DateChooserResult.Month).month,
                        onMonthSelected = {
                            chooserResult = DateChooserResult.Month(it)
                        }
                    )
                }

                DateChoice.Year -> {
                    val yearResult = chooserResult as DateChooserResult.Year
                    YearPicker(
                        selection = yearResult.year,
                        isFinancialYear = yearResult.isFinancialYear,
                        onChange = { year, isFinancialYear ->
                            chooserResult = DateChooserResult.Year(year, isFinancialYear)
                        }
                    )
                }

                DateChoice.Custom -> {
                    val customResult = chooserResult as DateChooserResult.Custom
                    DateRangePicker(
                        selection = customResult.start to customResult.end,
                        onChange = { (start, end) ->
                            chooserResult = DateChooserResult.Custom(start,end)
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun DateRangePicker(
    selection: Pair<LocalDate, LocalDate>,
    onChange: (Pair<LocalDate, LocalDate>)-> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        DatePicker(
            label = stringResource(R.string.label_date_start),
            selectedDate = selection.first,
            onDateSelected = { dateStart ->
                onChange(dateStart to selection.second)
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        DatePicker(
            label = stringResource(R.string.label_date_end),
            selectedDate = selection.second,
            onDateSelected = { dateEnd ->
                onChange(selection.first to dateEnd)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun YearPicker(
    selection: Int,
    onChange: (year: Int,isFinancialYear: Boolean)-> Unit,
    isFinancialYear: Boolean = false,
    minYear: Int = Year.now().value - 30,
    maxYear: Int = Year.now().value + 30
) {

    var financialYear by rememberSaveable { mutableStateOf(isFinancialYear) }
    var value by rememberSaveable { mutableStateOf(selection.toString()) }
    var valueError by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Financial Year",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = financialYear,
                onCheckedChange = {
                    financialYear = it
                    if (null == valueError) {
                        onChange(value.toInt(), it)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = value,
            onValueChange = {
                value = it
                val valueParse = it.toIntOrNull()
                valueError = if (it.isBlank()) {
                    "enter value"
                } else if (valueParse == null) {
                    "only numeric value accepted"
                } else if (valueParse !in minYear..maxYear) {
                    "value must be with in $minYear and $maxYear"
                } else {
                    null
                }

                if (null == valueError) {
                    onChange(valueParse!!, financialYear)
                }
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            label = {
                Text(stringResource(R.string.label_date_choice_year))
            },
            placeholder = {
                Text(
                    "YYYY",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            isError = valueError != null,
            supportingText = {
                Text(
                    valueError ?: "enter and value between $minYear and $maxYear",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (null == valueError) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                )

            }
        )
    }
}

@Composable
fun FinancialSummaryComponent(
    listMode: AppDestination.HistoryList.Mode,
    summary: FinancialSummary,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val caretRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "caretRotation"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row (always visible, toggles expand/collapse)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_financial_summary),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse summary" else "Expand summary",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(caretRotation)
                )
            }

            // Expanded KPI Content
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(250)) + fadeIn(tween(200)),
                exit = shrinkVertically(animationSpec = tween(250)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    // Row 1: Credit & Debit
                    if (listMode !is AppDestination.HistoryList.Mode.IncomeExpense) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SummaryKpiTile(
                                label = stringResource(R.string.label_total_credit),
                                amount = summary.totalCredit,
                                amountColor = ExpenseTrackerTheme.appColor.credit,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryKpiTile(
                                label = stringResource(R.string.label_total_debit),
                                amount = summary.totalDebit,
                                amountColor = ExpenseTrackerTheme.appColor.debit,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Row 2: Income & Expense
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryKpiTile(
                            label = stringResource(R.string.label_total_income),
                            amount = summary.totalIncome,
                            amountColor = ExpenseTrackerTheme.appColor.credit,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryKpiTile(
                            label = stringResource(R.string.label_total_expense),
                            amount = summary.totalExpense,
                            amountColor = ExpenseTrackerTheme.appColor.debit,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryKpiTile(
    label: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.SemiBold,
                color = amountColor,
                maxLines = 1
            )
        }
    }
}