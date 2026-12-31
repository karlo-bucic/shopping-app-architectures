package io.github.karlobucic.shopping.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.GroupColors

/** Chip of one group. With [onLongClick] a long press asks to delete the group. */
@Composable
fun GroupChip(
    name: String,
    selected: Boolean,
    colors: GroupColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    Chip(
        label = name,
        icon = if (selected) R.drawable.ic_check else null,
        selected = selected,
        containerColor = if (selected) colors.track else colors.container,
        contentColor = colors.content,
        onClick = onClick,
        modifier = modifier,
        onLongClick = onLongClick,
    )
}

/** Filter chip that shows the lists of every group. */
@Composable
fun AllGroupsChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Chip(
        label = stringResource(R.string.all_groups),
        icon = null,
        selected = selected,
        containerColor = if (selected) scheme.inverseSurface else scheme.surfaceVariant,
        contentColor = if (selected) scheme.inverseOnSurface else scheme.onSurface,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
fun NewGroupChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Chip(
        label = stringResource(R.string.new_group),
        icon = if (selected) R.drawable.ic_check else R.drawable.ic_add,
        selected = selected,
        containerColor = if (selected) scheme.surfaceVariant else scheme.surface,
        contentColor = scheme.onSurfaceVariant,
        onClick = onClick,
        modifier = modifier,
        dashedBorderColor = scheme.outline,
    )
}

@Composable
private fun Chip(
    label: String,
    @DrawableRes icon: Int?,
    selected: Boolean,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dashedBorderColor: Color? = null,
    onLongClick: (() -> Unit)? = null,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .combinedClickable(
                role = Role.RadioButton,
                onLongClickLabel = stringResource(R.string.delete_group).takeIf { onLongClick != null },
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .semantics { this.selected = selected },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .dashedBorder(dashedBorderColor)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            if (icon != null) {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(16.dp))
            }
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

private fun Modifier.dashedBorder(color: Color?): Modifier =
    if (color == null) {
        this
    } else {
        drawWithContent {
            drawContent()
            val width = 1.dp.toPx()
            val dash = 4.dp.toPx()
            drawRoundRect(
                color = color,
                topLeft = Offset(width / 2, width / 2),
                size = Size(size.width - width, size.height - width),
                cornerRadius = CornerRadius(size.height / 2),
                style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
            )
        }
    }
