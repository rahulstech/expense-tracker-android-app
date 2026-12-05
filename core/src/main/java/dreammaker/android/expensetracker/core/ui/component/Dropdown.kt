package dreammaker.android.expensetracker.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.core.ui.ExpenseTrackerTheme


@Composable
fun <T> Dropdown(
    items: List<T>,
    onClickItem: (T) -> Unit,
    anchor: @Composable (expanded: Boolean, onToggle: ()->Unit) -> Unit,
    item: @Composable (T)-> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.heightIn(max = 240.dp)
            .semantics {
                role = Role.DropdownList
                stateDescription = if (expanded) "Expanded" else "Collapsed" // TODO: use string resource
            }
            .then(modifier)
    ) {
        anchor(expanded) { expanded = !expanded }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp),
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { item(item) },
                    onClick = {
                        onClickItem(item)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun <T> DropdownSelector(
    items: List<T>,
    onChange: (T) -> Unit,
    anchor: @Composable (expanded: Boolean, onToggle: ()->Unit) -> Unit,
    item: @Composable (T)-> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.heightIn(max = 240.dp)
            .semantics {
                role = Role.DropdownList
                stateDescription = if (expanded) "Expanded" else "Collapsed" // TODO: use string resource
            }
            .then(modifier)
    ) {
        anchor(expanded) { expanded = !expanded }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp),
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { item(item) },
                    onClick = {
                        onChange(item)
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
    onClick: (()-> Unit)? = null,
    containerColor: Color = Color.Transparent,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    border: BorderStroke? = null
) {
    AssistChip(
        modifier = modifier,
        onClick = { onClick?.invoke() },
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
        border = border,
    )
}


@Composable
fun DropdownItem(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Text(
        text,
        modifier = Modifier.wrapContentWidth().then(modifier)
    )
}

@Composable
fun DropdownSelectorItem(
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
                onChange = { selection = it },
                anchor = { expanded, onToggle ->
                    DropdownAnchor(
                        selection,
                        expanded = expanded,
                        onClick = onToggle
                    )
                },
                item = { item ->
                    DropdownSelectorItem(
                        item,
                        selection == item
                    )
                },
            )
        }
    }
}
