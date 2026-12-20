package io.github.karlobucic.shopping.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.karlobucic.shopping.core.ui.R

/** Back button and a menu for deleting the bought items or the whole list. */
@Composable
fun ListDetailTopBar(
    canDeleteBought: Boolean,
    onBack: () -> Unit,
    onDeleteBought: () -> Unit,
    onDeleteList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMenuOpen by remember { mutableStateOf(false) }
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        BarButton(R.drawable.ic_arrow_back, stringResource(R.string.back), onClick = onBack)
        Box {
            BarButton(R.drawable.ic_more, stringResource(R.string.more_options), onClick = { isMenuOpen = true })
            DropdownMenu(
                expanded = isMenuOpen,
                onDismissRequest = { isMenuOpen = false },
                shape = MaterialTheme.shapes.small,
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.delete_bought)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_check_all), contentDescription = null) },
                    enabled = canDeleteBought,
                    onClick = {
                        isMenuOpen = false
                        onDeleteBought()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.delete_list)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null) },
                    colors = MenuDefaults.itemColors(
                        textColor = MaterialTheme.colorScheme.onErrorContainer,
                        leadingIconColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    onClick = {
                        isMenuOpen = false
                        onDeleteList()
                    },
                )
            }
        }
    }
}

@Composable
private fun BarButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(painterResource(icon), contentDescription = label)
    }
}
