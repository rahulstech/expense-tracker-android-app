package dreammaker.android.expensetracker.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme
import dreammaker.android.expensetracker.core.ui.component.DropdownAnchor
import dreammaker.android.expensetracker.core.ui.component.DropdownSelector
import dreammaker.android.expensetracker.core.ui.component.DropdownSelectorItem
import dreammaker.android.expensetracker.core.ui.helper.shimmer
import dreammaker.android.expensetracker.ui.util.getTextColor
import dreammaker.android.expensetracker.util.toCurrencyString
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.HistoryTotalIncomeTotalExpense
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

private val RecentCardWidth = 96.dp
private val RecentCardHeight = 132.dp

@Composable
fun DrawerHeader(appVersionName: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher),
                contentDescription = null,
                modifier = Modifier.size(56.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = appVersionName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SectionTotalBalance(
    isLoading: Boolean,
    totalBalance: String,
    balanceColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.label_total_balance),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .size(width = 200.dp, height = 32.dp)
                        .clip(MaterialTheme.shapes.small)
                        .shimmer()
                )
            } else {
                Text(
                    text = totalBalance,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = balanceColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
        if (summary.totalIncome > BigDecimal.ZERO) {
            summary.totalExpense
                .divide(summary.totalIncome, 4, RoundingMode.HALF_UP)
                .toFloat()
                .coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    val isHighSpend = spendRatio > 0.85f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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

            // 2. KPI Split Tiles
            AnimatedContent(
                targetState = isLoading to summary,
                label = "KpiTransition"
            ) { (loading, currentSummary) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (loading) {
                        repeat(2) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .clip(MaterialTheme.shapes.large)
                                    .shimmer()
                            )
                        }
                    } else {
                        KpiTile(
                            title = stringResource(R.string.label_total_income),
                            amount = currentSummary.totalIncome.toCurrencyString(),
                            icon = painterResource(R.drawable.ic_income),
                            containerColor = ExpenseTrackerTheme.appColor.creditContainer,
                            contentColor = ExpenseTrackerTheme.appColor.onCreditContainer,
                            modifier = Modifier.weight(1f)
                        )

                        KpiTile(
                            title = stringResource(R.string.label_total_expense),
                            amount = currentSummary.totalExpense.toCurrencyString(),
                            icon = painterResource(R.drawable.ic_expense),
                            containerColor = ExpenseTrackerTheme.appColor.debitContainer,
                            contentColor = ExpenseTrackerTheme.appColor.onDebitContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Expense-to-Income Progress Indicator
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .size(width = 72.dp, height = 14.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .shimmer()
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 84.dp, height = 14.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .shimmer()
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.label_expense_ratio),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = stringResource(
                                R.string.label_percentage_of_income,
                                (spendRatio * 100).roundToInt()
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .shimmer()
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { spendRatio },
                        modifier = Modifier.fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = if (isHighSpend) ExpenseTrackerTheme.appColor.debit
                        else ExpenseTrackerTheme.appColor.credit,
                        trackColor = if (isHighSpend) ExpenseTrackerTheme.appColor.debitContainer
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
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.label_add_income_expense),
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                }

                OutlinedButton(
                    onClick = onViewIncomeExpenseClick,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_view_all),
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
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
fun SectionRecentAccounts(
    isLoading: Boolean,
    accounts: List<Account>,
    onViewAll: () -> Unit,
    onAccountClick: (Account) -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionRecentItems(
        title = stringResource(R.string.label_accounts),
        createLabel = stringResource(R.string.label_create_account),
        keyPrefix = "recent_account",
        isLoading = isLoading,
        items = accounts,
        itemId = { it.id },
        itemIcon = { painterResource(R.drawable.ic_account) },
        itemPrimaryText = { it.name },
        itemSecondaryText = { it.balance.toCurrencyString() },
        itemSecondaryTextColor = { it.balance.getTextColor() },
        onViewAll = onViewAll,
        onItemClick = onAccountClick,
        onCreateClick = onCreateAccount,
        modifier = modifier
    )
}

@Composable
fun SectionRecentGroups(
    isLoading: Boolean,
    groups: List<Group>,
    onViewAll: () -> Unit,
    onClickGroup: (Group) -> Unit,
    onCreateGroup: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionRecentItems(
        title = stringResource(R.string.label_groups),
        createLabel = stringResource(R.string.label_create_group),
        keyPrefix = "recent_group",
        isLoading = isLoading,
        items = groups,
        itemId = { it.id },
        itemIcon = { painterResource(R.drawable.ic_group) },
        itemPrimaryText = { it.name },
        itemSecondaryText = { it.balance.toCurrencyString() },
        itemSecondaryTextColor = { it.balance.getTextColor() },
        onViewAll = onViewAll,
        onItemClick = onClickGroup,
        onCreateClick = onCreateGroup,
        modifier = modifier
    )
}

@Composable
private fun <T> SectionRecentItems(
    title: String,
    createLabel: String,
    keyPrefix: String,
    isLoading: Boolean,
    items: List<T>,
    itemId: (T) -> Any,
    itemIcon: @Composable () -> Painter,
    itemPrimaryText: (T) -> String,
    itemSecondaryText: (T) -> String,
    itemSecondaryTextColor: @Composable (T) -> Color,
    onViewAll: () -> Unit,
    onItemClick: (T) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    onClick = onViewAll,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = MaterialTheme.shapes.large
                ) {
                    Text(
                        text = stringResource(R.string.label_view_all),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLoading) {
                    items(
                        count = 3,
                        key = { "${keyPrefix}_placeholder_$it" },
                        contentType = { "${keyPrefix}_placeholder" }
                    ) {
                        RecentItemLoadingComponent()
                    }
                } else {
                    items(
                        items = items,
                        key = { "${keyPrefix}_${itemId(it)}" },
                        contentType = { keyPrefix }
                    ) { item ->
                        RecentItemComponent(
                            icon = itemIcon(),
                            primaryText = itemPrimaryText(item),
                            secondaryText = itemSecondaryText(item),
                            secondaryTextColor = itemSecondaryTextColor(item),
                            onClick = { onItemClick(item) }
                        )
                    }

                    item(
                        key = "${keyPrefix}_create",
                        contentType = "${keyPrefix}_create"
                    ) {
                        CreateItemCard(
                            label = createLabel,
                            onClick = onCreateClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateItemCard(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(RecentCardWidth)
            .height(RecentCardHeight),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, alignment = Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = label,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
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
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = amount,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateRangeDropdown(
    selected: IncomeExpenseDateRange,
    onChange: (IncomeExpenseDateRange) -> Unit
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
        item = { item ->
            DropdownSelectorItem(
                stringResource(item.label),
                selected = selected == item
            )
        }
    )
}

@Composable
private fun RecentItemComponent(
    icon: Painter,
    primaryText: String,
    secondaryText: String,
    secondaryTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(RecentCardWidth)
            .height(RecentCardHeight),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, alignment = Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = primaryText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Text(
                text = secondaryText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = secondaryTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentItemLoadingComponent(
    modifier: Modifier = Modifier
) {
    val containerColor = MaterialTheme.colorScheme.surfaceContainer
    val contentColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .width(RecentCardWidth)
            .height(RecentCardHeight)
            .clip(MaterialTheme.shapes.medium)
            .background(color = containerColor)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .shimmer(contentColor)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .height(8.dp)
                .width(72.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .shimmer(contentColor)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .height(8.dp)
                .width(56.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .shimmer(contentColor)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .height(8.dp)
                .width(64.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .shimmer(contentColor)
        )
    }
}