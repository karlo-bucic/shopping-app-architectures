package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.GroupColors

/** Group, name and progress of the list that is open. */
@Composable
fun ListDetailHeader(
    name: String,
    groupName: String,
    boughtCount: Int,
    itemCount: Int,
    colors: GroupColors,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(if (itemCount == 0) 0f else boughtCount.toFloat() / itemCount)
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = groupName,
            style = MaterialTheme.typography.labelLarge,
            color = colors.content,
            modifier = Modifier
                .background(colors.container, CircleShape)
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = colors.accent,
                trackColor = colors.container,
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp),
            )
            Text(
                text = stringResource(R.string.list_count, boughtCount, itemCount),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Label that separates the bought items from the rest. */
@Composable
fun BoughtItemsLabel(count: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.bought_items, count),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.semantics { heading() },
    )
}
