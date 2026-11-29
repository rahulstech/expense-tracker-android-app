package dreammaker.android.expensetracker.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.helper.shimmer
import dreammaker.android.expensetracker.ui.component.DropdownAnchor
import dreammaker.android.expensetracker.ui.component.DropdownItem
import dreammaker.android.expensetracker.ui.component.DropdownSelector
import dreammaker.android.expensetracker.util.getTextColor
import dreammaker.android.expensetracker.util.toCurrencyString
import rahulstech.android.expensetracker.domain.model.HistoryTotalIncomeTotalExpense
import java.math.BigDecimal

@Composable
fun SectionHeader(
    title: String,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider(
            modifier = Modifier.weight(1f)
                .padding(horizontal = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        TextButton(
            onClick = onViewAll,
            contentPadding = PaddingValues(horizontal = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.label_view_all).uppercase(),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun EmptyRecentListComponent(
    label: String,
    buttonLabel: String,
    onAdd: ()-> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("tag_noRecentAccounts_label")
        )

        Spacer(modifier = Modifier.height(6.dp))

        TextButton(
            onClick = onAdd,
            shape = MaterialTheme.shapes.large
        ) {
            Text(
                buttonLabel,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
fun RecentItemComponent(
    icon: Painter,
    name: String,
    balance: BigDecimal,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.width(90.dp)
            .wrapContentHeight(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(40.dp)
                    .clip(CircleShape)
                    .background(color = MaterialTheme.colorScheme.surfaceContainer)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint =MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = balance.toCurrencyString(),
                style = MaterialTheme.typography.labelSmall,
                color = balance.getTextColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RecentItemLoadingComponent(
    modifier: Modifier = Modifier
) {
    val containerColor = MaterialTheme.colorScheme.surfaceContainer
    val contentColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier.width(90.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(color = containerColor)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(40.dp)
                .clip(CircleShape)
                .shimmer(contentColor)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.height(8.dp)
                .width(72.dp)
                .shimmer(contentColor)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier.height(8.dp)
                .width(58.dp)
                .shimmer(contentColor)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier.height(8.dp)
                .width(64.dp)
                .shimmer(contentColor)
        )
    }
}




@Composable
fun SectionIncomeExpense(
    isLoading: Boolean,
    selectedRange: IncomeExpenseDateRange,
    summary: HistoryTotalIncomeTotalExpense,
    onRangeSelected: (IncomeExpenseDateRange) -> Unit,
    onAddIncomeExpenseClick: () -> Unit,
    onViewIncomeExpenseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spendRatio = remember(summary) {
        if (summary.totalIncome > BigDecimal.ZERO) (summary.totalExpense / summary.totalIncome).toFloat().coerceIn(0f, 1f)
        else 0f
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Row: Title + Date Range Dropdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_income_and_expense),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                DateRangeDropdown(
                    selected = selectedRange,
                    onChange = onRangeSelected
                )
            }

            // 2. KPI Split Tiles (Animated on range change)

            if (isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.weight(1f).height(100.dp)
                            .clip(MaterialTheme.shapes.large)
                            .shimmer()
                    )

                    Box(
                        modifier = Modifier.weight(1f).height(100.dp)
                            .clip(MaterialTheme.shapes.large)
                            .shimmer()
                    )
                }
            }
            else {
                AnimatedContent(
                    targetState = summary,
                    label = "KpiTransition"
                ) { currentSummary ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KpiTile(
                            title = stringResource(R.string.label_total_income),
                            amount = currentSummary.totalIncome.toCurrencyString(),
                            icon = painterResource(R.drawable.outline_trending_up),
                            containerColor = ExpenseTrackerTheme.appColor.creditContainer,
                            contentColor = ExpenseTrackerTheme.appColor.onCreditContainer,
                            modifier = Modifier.weight(1f)
                        )

                        KpiTile(
                            title = stringResource(R.string.label_total_expense),
                            amount = currentSummary.totalExpense.toCurrencyString(),
                            icon = painterResource(R.drawable.round_shopping_bag),
                            containerColor = ExpenseTrackerTheme.appColor.debitContainer,
                            contentColor = ExpenseTrackerTheme.appColor.onDebitContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Expense-to-Income Progress Indicator
            if (isLoading) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier.size(width = 56.dp, height = 14.dp)
                                .shimmer()
                        )

                        Box(
                            modifier = Modifier.size(width = 84.dp, height = 14.dp)
                                .shimmer()
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth().height(16.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .shimmer()
                    )
                }
            }
            else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.label_expense_ratio),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.label_percentage_of_income, (spendRatio * 100).toInt()),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { spendRatio },
                        modifier = Modifier.fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = if (spendRatio > 0.85f) ExpenseTrackerTheme.appColor.debit
                        else ExpenseTrackerTheme.appColor.credit,
                        trackColor = if (spendRatio > 0.85f) ExpenseTrackerTheme.appColor.debitContainer
                        else ExpenseTrackerTheme.appColor.creditContainer
                    )
                }
            }


            // 4. Navigation Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = onAddIncomeExpenseClick,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.label_add_entry), maxLines = 1)
                }

                OutlinedButton(
                    onClick = onViewIncomeExpenseClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Text(stringResource(R.string.label_view_all), maxLines = 1)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiTile(
    title: String,
    amount: String,
    icon: Painter,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    MaterialTheme.shapes.large
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier.size(28.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = title,
                        tint = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }

            Text(
                text = amount,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRangeDropdown(
    selected: IncomeExpenseDateRange,
    onChange: (IncomeExpenseDateRange) -> Unit,
) {
    DropdownSelector(
        items = IncomeExpenseDateRange.entries,
        onChange = onChange,
        anchor = { expanded, onToggle ->
            DropdownAnchor(
                stringResource(selected.label),
                expanded = expanded,
                onClick = onToggle,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        },
        itemContent = { item ->
            DropdownItem(
                stringResource(item.label),
                selected = selected == item,
            )
        }
    )
}

