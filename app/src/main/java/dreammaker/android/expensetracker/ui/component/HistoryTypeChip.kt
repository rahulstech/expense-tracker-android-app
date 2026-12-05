package dreammaker.android.expensetracker.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.ui.util.toVisual
import rahulstech.android.expensetracker.domain.model.HistoryType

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
fun HistoryTypeChip(
    icon: Painter,
    labelText: String,
    selected: Boolean,
    onClick: ()-> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelStyle: TextStyle = MaterialTheme.typography.labelLarge,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
    unselectedContainerColor: Color = Color.Transparent,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    unselectedContentColor: Color = MaterialTheme.colorScheme.primary
) {
    FilterChip(
        modifier = modifier,
        enabled = enabled,
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) selectedContentColor else unselectedContentColor,
                modifier = Modifier.size(20.dp)
            )
        },
        label = {
            Text(
                labelText,
                style = labelStyle,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        shape = MaterialTheme.shapes.extraLarge,
        colors = FilterChipDefaults.filterChipColors(
            labelColor = unselectedContentColor,
            selectedLabelColor = selectedContentColor,
            disabledLabelColor = if (selected) selectedContentColor.copy(alpha = .38f) else unselectedContentColor.copy(alpha = .38f),
            selectedContainerColor = selectedContainerColor,
            containerColor = unselectedContainerColor,
            disabledContainerColor = if (selected) selectedContainerColor.copy(alpha = .38f) else unselectedContainerColor.copy(alpha = .38f)
        ),
        border = BorderStroke(1.dp, selectedContainerColor)
    )
}