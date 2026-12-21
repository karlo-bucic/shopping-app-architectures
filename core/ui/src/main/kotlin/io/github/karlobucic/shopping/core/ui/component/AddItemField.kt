package io.github.karlobucic.shopping.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R

/**
 * Quick add row: the name field and the quantity stepper share one box, the add button sits next to it.
 *
 * The stepper reports every requested quantity, even 0. Keeping it valid is
 * up to the caller.
 */
@Composable
fun AddItemField(
    name: String,
    quantity: Int,
    onNameChange: (String) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    isNameError: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val errorBorder = if (isNameError) Modifier.border(1.5.dp, scheme.error, shape) else Modifier
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clip(shape)
                .background(scheme.surfaceVariant)
                .then(errorBorder),
        ) {
            FilledInput(
                value = name,
                onValueChange = onNameChange,
                label = stringResource(R.string.add_item),
                placeholder = stringResource(R.string.add_item),
                isError = isNameError,
                onDone = onAdd,
                isFilled = false,
                modifier = Modifier.weight(1f),
            )
            VerticalDivider(color = scheme.outlineVariant, modifier = Modifier.height(24.dp))
            QuantityStepper(quantity = quantity, onQuantityChange = onQuantityChange)
        }
        Surface(
            onClick = onAdd,
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.add_item))
            }
        }
    }
}

@Composable
private fun QuantityStepper(quantity: Int, onQuantityChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepperButton(R.drawable.ic_remove, stringResource(R.string.decrease_quantity)) {
            onQuantityChange(quantity - 1)
        }
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 20.dp),
        )
        StepperButton(R.drawable.ic_add, stringResource(R.string.increase_quantity)) {
            onQuantityChange(quantity + 1)
        }
    }
}

@Composable
private fun StepperButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 34.dp, height = 48.dp)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}
