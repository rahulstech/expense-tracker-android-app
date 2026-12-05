package dreammaker.android.expensetracker.ui.history.viewhistory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.helper.shimmer
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.util.Pill
import dreammaker.android.expensetracker.util.toCurrencyString
import rahulstech.android.expensetracker.domain.model.Account
import rahulstech.android.expensetracker.domain.model.Group
import rahulstech.android.expensetracker.domain.model.HistoryType
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")

@Composable
fun TypeAndAmountComponent(
    type: HistoryType,
    amount: BigDecimal
) {
    SectionScaffold(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(top = 48.dp, bottom = 48.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            type.Pill()

            Text(
                text = amount.toCurrencyString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}


@Composable
fun NoteComponent(note: String) {
    SectionScaffold (modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = stringResource(R.string.label_note),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = note,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun AccountsOfTransferComponent(
    srcAccount: Account,
    dstAccount: Account
) {
    SectionScaffold(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = stringResource(R.string.label_accounts),
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    srcAccount.name,
                    style = MaterialTheme.typography.headlineSmall
                )

                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )

                Text(
                    dstAccount.name,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}

@Composable
fun DetailsComponent(
    type: HistoryType,
    date: LocalDate,
    account: Account?,
    group: Group?
) {
    SectionScaffold(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            account.takeIf { type != HistoryType.TRANSFER }?.let { account ->
                DetailsItemComponent(
                    label = stringResource(R.string.label_account),
                    modifier = Modifier.fillMaxWidth(),
                    showDivider = true
                ) {
                    DetailsItemText(account.name)
                }
            }

            DetailsItemComponent(
                label = stringResource(R.string.label_date),
                modifier = Modifier.fillMaxWidth(),
                showDivider = group != null
            ) {
                DetailsItemText(date.format(DATE_FORMAT))
            }

            group?.let { group ->
                DetailsItemComponent(
                    label = stringResource(R.string.label_group),
                    modifier = Modifier.fillMaxWidth(),
                    showDivider = false
                ) {
                    group.Pill()
                }
            }
        }
    }
}

@Composable
fun DetailsItemComponent(
    label: String,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    text: @Composable ()-> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall
            )

            text()
        }

        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Composable
fun DetailsItemText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
fun SectionScaffold(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    content: @Composable ()-> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        content()
    }
}


@Composable
fun LoadingComponent() {

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        SectionScaffold(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, alignment = Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(64.dp, 24.dp).shimmer())

                Box(modifier = Modifier.size(160.dp, 32.dp).shimmer())
            }
        }

        SectionScaffold(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(modifier = Modifier.size(72.dp, 14.dp).shimmer())

                Box(modifier = Modifier.size(220.dp, 16.dp).shimmer())
            }
        }

        SectionScaffold(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                repeat(3) { index ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(modifier = Modifier.size(56.dp, 12.dp).shimmer())

                        Box(modifier = Modifier.size(120.dp, 16.dp).shimmer())
                    }

                    if (index < 2) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}


@Composable
fun ViewHistoryDialogComponent(
    showDialog: UiDialog,
    onUiEvent: (ViewHistoryUiEvent) -> Unit
) {
    when(showDialog) {
        is UiDialog.ConfirmDelete -> {

            showDialog.Dialog(
                body = stringResource(R.string.message_warning_delete_history),
                onConfirm = {
                    onUiEvent(ViewHistoryUiEvent.ConfirmDelete)
                },
                onDismiss = {
                    onUiEvent(ViewHistoryUiEvent.DismissDialog)
                }
            )
        }

        is UiDialog.PendingDelete -> {
            showDialog.Dialog()
        }

        is UiDialog.DeleteError -> {
            showDialog.Dialog(body = stringResource(R.string.message_delete_history_unsuccessful)) { onUiEvent(ViewHistoryUiEvent.DismissDialog) }
        }

        else -> {}
    }
}
