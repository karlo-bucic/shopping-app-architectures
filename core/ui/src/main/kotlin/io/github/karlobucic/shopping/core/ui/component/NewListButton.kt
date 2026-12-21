package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R

/** Floating "+" button for a new list, with a softer shadow than the Material default. */
@Composable
fun NewListButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 2.dp,
            pressedElevation = 3.dp,
            focusedElevation = 2.dp,
            hoveredElevation = 3.dp,
        ),
        modifier = modifier,
    ) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.new_list))
    }
}
