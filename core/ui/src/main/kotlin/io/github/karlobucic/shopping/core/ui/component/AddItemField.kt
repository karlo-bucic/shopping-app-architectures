package io.github.karlobucic.shopping.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.karlobucic.shopping.core.ui.R

/**
 * Quick add form: the name field and the quantity stepper share one box, the add button sits next to it
 * and the units are in the row below.
 *
 * [quantity] is null while the number is deleted, and [defaultQuantity] is shown as a hint until a new one is typed.
 */
@Composable
fun AddItemField(
    name: String,
    quantity: Int?,
    defaultQuantity: Int,
    units: List<String>,
    selectedUnitIndex: Int,
    onNameChange: (String) -> Unit,
    onQuantityChange: (Int?) -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onUnitClick: (Int) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    isNameError: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val errorBorder = if (isNameError) Modifier.border(1.5.dp, scheme.error, shape) else Modifier
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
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
                StepperButton(R.drawable.ic_remove, stringResource(R.string.decrease_quantity), onDecrease)
                QuantityInput(quantity, defaultQuantity, onQuantityChange, onDone = onAdd)
                StepperButton(R.drawable.ic_add, stringResource(R.string.increase_quantity), onIncrease)
            }
            AddButton(onClick = onAdd)
        }
        UnitPicker(units = units, selectedIndex = selectedUnitIndex, onUnitClick = onUnitClick)
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.add_item))
        }
    }
}

/** Number that can be typed in. A click selects all of it, so the new number replaces the old one. */
@Composable
private fun QuantityInput(
    quantity: Int?,
    defaultQuantity: Int,
    onQuantityChange: (Int?) -> Unit,
    onDone: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val label = stringResource(R.string.quantity)
    val text = quantity?.toString().orEmpty()
    var selection by remember { mutableStateOf(TextRange.Zero) }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) selection = TextRange(0, text.length)
    }
    val textStyle = MaterialTheme.typography.labelLarge.copy(textAlign = TextAlign.Center)
    BasicTextField(
        value = TextFieldValue(text, selection),
        onValueChange = { field ->
            selection = field.selection
            if (field.text != text) {
                onQuantityChange(field.text.filter { it in '0'..'9' }.take(MAX_DIGITS).toIntOrNull())
            }
        },
        interactionSource = interactionSource,
        singleLine = true,
        textStyle = textStyle.copy(color = scheme.onSurface),
        cursorBrush = SolidColor(scheme.primary),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier
            .width(36.dp)
            .semantics { contentDescription = label },
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.Center, modifier = Modifier.heightIn(min = 48.dp)) {
                if (quantity == null) {
                    Text(text = defaultQuantity.toString(), style = textStyle, color = scheme.outline)
                }
                innerTextField()
            }
        },
    )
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

private const val MAX_DIGITS = 4
