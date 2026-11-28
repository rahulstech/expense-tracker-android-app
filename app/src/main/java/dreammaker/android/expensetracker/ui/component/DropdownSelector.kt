package dreammaker.android.expensetracker.ui.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownSelector(
    items: List<T>,
    onItemSelected: (T) -> Unit,
    anchor: @Composable ExposedDropdownMenuBoxScope.(expanded: Boolean) -> Unit,
    itemContent: @Composable (T)-> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        anchor(expanded)

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp),
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { itemContent(item) },
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownAnchor(
    label: String,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    AssistChip(
        modifier = modifier,
        onClick = {
            // The menuAnchor modifier handles expansion state, no need to handle it manually
        },
        label = {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        trailingIcon = {
            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = containerColor,
            labelColor = contentColor,
            trailingIconContentColor = contentColor,
        ),
        shape = MaterialTheme.shapes.extraLarge,
        border = null,
    )
}


@Composable
fun DropdownItem(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.wrapContentWidth().then(modifier)
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
private fun DropdownSelectorPreview() {
    var selection by remember { mutableStateOf("2023") }

    ExpenseTrackerTheme {
        Surface {
            DropdownSelector(
                items = listOf("2023", "2024", "2025", "2026"),
                onItemSelected = { selection = it },
                anchor = { expanded ->
                    DropdownAnchor(selection, expanded = expanded)
                },
                itemContent = { item ->
                    DropdownItem(item, selection == item)
                },
            )
        }
    }
}
