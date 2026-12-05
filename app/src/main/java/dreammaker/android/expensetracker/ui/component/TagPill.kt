package dreammaker.android.expensetracker.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme

@Composable
fun TagPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: (@Composable ()-> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.large,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    onClick: (()-> Unit)? = null
) {
    Surface(
        onClick = { onClick?.invoke() },
        color = containerColor,
        contentColor = contentColor,
        shape = shape
    ) {
        Row(
            modifier = Modifier.padding(
                start = if (null == icon) 12.dp else 6.dp,
                end = 12.dp,
                top = 6.dp,
                bottom = 6.dp
            ).then(modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            icon?.invoke()

            Text(
                text = text,
                style = textStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}



@PreviewLightDark
@Composable
private fun TagPillPreview() {
    ExpenseTrackerTheme {
        TagPill(
            "Transfer",
            icon = {
                Icon(painterResource(R.drawable.ic_transfer), null)
            },
            containerColor = ExpenseTrackerTheme.appColor.transferContainer,
            contentColor = ExpenseTrackerTheme.appColor.onTransferContainer,
        )
    }
}

@PreviewLightDark
@Composable
private fun TagPillWithoutIconPreview() {
    ExpenseTrackerTheme {
        TagPill(
            "Credit",
            containerColor = ExpenseTrackerTheme.appColor.creditContainer,
            contentColor = ExpenseTrackerTheme.appColor.onCreditContainer,
        )
    }
}