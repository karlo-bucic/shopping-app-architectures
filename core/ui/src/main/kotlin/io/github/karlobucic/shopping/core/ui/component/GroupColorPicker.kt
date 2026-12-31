package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.GROUP_COLOR_COUNT
import io.github.karlobucic.shopping.core.ui.theme.groupColors

/** All group colours laid out in rows. Colours are identified by their index, see [groupColors]. */
@Composable
internal fun GroupColorPicker(
    selectedIndex: Int,
    onColorClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val names = stringArrayResource(R.array.group_color_names)
    Column(modifier = modifier.selectableGroup()) {
        (0 until GROUP_COLOR_COUNT).chunked(COLORS_PER_ROW).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { index ->
                    ColorOption(
                        name = names[index],
                        index = index,
                        isSelected = index == selectedIndex,
                        onClick = { onColorClick(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorOption(
    name: String,
    index: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = groupColors(index)
    val ring = if (isSelected) Modifier.border(2.dp, colors.accent, CircleShape) else Modifier
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .background(colors.track, CircleShape)
                .then(ring),
        ) {
            if (isSelected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = colors.content,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private const val COLORS_PER_ROW = 7
