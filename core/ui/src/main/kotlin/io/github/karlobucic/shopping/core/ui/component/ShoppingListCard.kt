package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.GroupColors

@Composable
fun ShoppingListCard(
    name: String,
    boughtCount: Int,
    itemCount: Int,
    isCompleted: Boolean,
    colors: GroupColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = colors.container,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when {
                        isCompleted -> stringResource(R.string.list_completed)
                        itemCount == 0 -> stringResource(R.string.list_empty)
                        else -> stringResource(R.string.list_progress, boughtCount, itemCount)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.contentVariant,
                )
            }
            ProgressRing(
                boughtCount = boughtCount,
                itemCount = itemCount,
                isCompleted = isCompleted,
                colors = colors,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}
