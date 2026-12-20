package io.github.karlobucic.shopping.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
 * Quick add row with a name field, a quantity stepper and an add button.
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
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        FilledInput(
            value = name,
            onValueChange = onNameChange,
            label = stringResource(R.string.add_item),
            placeholder = stringResource(R.string.add_item),
            isError = isNameError,
            onDone = onAdd,
            modifier = Modifier.weight(1f),
        )
        QuantityStepper(quantity = quantity, onQuantityChange = onQuantityChange)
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
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(scheme.surfaceVariant),
    ) {
        StepperButton(R.drawable.ic_remove, stringResource(R.string.decrease_quantity)) {
            onQuantityChange(quantity - 1)
        }
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = scheme.onSurface,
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
            .size(width = 40.dp, height = 48.dp)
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
