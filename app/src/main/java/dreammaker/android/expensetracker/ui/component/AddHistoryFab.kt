package dreammaker.android.expensetracker.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dreammaker.android.expensetracker.ui.navigation.AppDestination


@Composable
fun AddHistoryFab(
    types: List<AppDestination.HistoryInput.Type>,
    onClickType: (AppDestination.HistoryInput.Type)-> Unit,
) {
    if (types.size > 1) {
        var expanded by remember { mutableStateOf(false) }
        val rotation by animateFloatAsState(
            targetValue = if (expanded) 45f else 0f,
            animationSpec = tween(250),
            label = "fab_rotation"
        )

        Column(
            modifier = Modifier.width(IntrinsicSize.Max),
            horizontalAlignment = Alignment.End
        ){

            FabMenu(
                expanded = expanded,
                types = types,
                onClickType = {
                    expanded = !expanded
                    onClickType(it)
                }
            )

            Fab(
                onClick = { expanded = !expanded },
                rotation = rotation
            )
        }
    }
    else {
        Fab(
            onClick = { onClickType(types[0]) },
        )
    }
}


@Composable
private fun Fab(onClick: ()-> Unit, rotation: Float = 0f) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = CircleShape
    ) {
        Icon(
            Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.rotate(rotation)
        )
    }
}

@Composable
private fun FabMenu(
    expanded: Boolean,
    types: List<AppDestination.HistoryInput.Type>,
    onClickType: (AppDestination.HistoryInput.Type)-> Unit,
) {
    AnimatedVisibility(
        visible = expanded,
        enter = expandVertically(
            animationSpec = tween(250),
            expandFrom = Alignment.Bottom
        ),
        exit = shrinkVertically(
            animationSpec = tween(200),
            shrinkTowards = Alignment.Bottom
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End
        ) {
            types.forEach { type ->
                TagPill(
                    onClick = { onClickType(type) },
                    text = stringResource(type.addLabelResource),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}