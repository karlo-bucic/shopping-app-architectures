package io.github.karlobucic.shopping.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R
import io.github.karlobucic.shopping.core.ui.theme.GroupColors

@Composable
fun ShoppingItemRow(
    name: String,
    quantity: Int,
    unit: String,
    isBought: Boolean,
    colors: GroupColors,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = isBought, role = Role.Checkbox, onValueChange = { onToggle() })
            .heightIn(min = 48.dp),
    ) {
        RoundCheckMark(isChecked = isBought, color = colors.accent)
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isBought) scheme.onSurfaceVariant else scheme.onSurface,
            textDecoration = if (isBought) TextDecoration.LineThrough else null,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.item_quantity, quantity, unit),
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier
                .background(scheme.surfaceVariant, CircleShape)
                .padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun RoundCheckMark(isChecked: Boolean, color: Color) {
    val shape = if (isChecked) {
        Modifier.background(color, CircleShape)
    } else {
        Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(24.dp).then(shape)) {
        if (isChecked) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
