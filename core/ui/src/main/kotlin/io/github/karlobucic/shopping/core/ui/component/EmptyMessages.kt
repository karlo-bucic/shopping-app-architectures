package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.GroupColors

/** Shown instead of the lists when there are none. */
@Composable
fun NoListsMessage(modifier: Modifier = Modifier) {
    EmptyMessage(
        title = stringResource(R.string.no_lists_title),
        hint = stringResource(R.string.no_lists_hint),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        iconColor = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

/** Shown instead of the items when the list has none. */
@Composable
fun NoItemsMessage(colors: GroupColors, modifier: Modifier = Modifier) {
    EmptyMessage(
        title = stringResource(R.string.no_items_title),
        hint = stringResource(R.string.no_items_hint),
        containerColor = colors.container,
        iconColor = colors.accent,
        modifier = modifier,
    )
}

@Composable
private fun EmptyMessage(
    title: String,
    hint: String,
    containerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 56.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(bottom = 10.dp)
                .size(72.dp)
                .background(containerColor, CircleShape),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_list),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(32.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
