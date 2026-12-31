package io.github.karlobucic.shopping.mvvm.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.ui.component.AddItemField
import io.github.karlobucic.shopping.core.ui.component.BoughtItemsLabel
import io.github.karlobucic.shopping.core.ui.component.DeleteListDialog
import io.github.karlobucic.shopping.core.ui.component.ListDetailHeader
import io.github.karlobucic.shopping.core.ui.component.ListDetailTopBar
import io.github.karlobucic.shopping.core.ui.component.NoItemsMessage
import io.github.karlobucic.shopping.core.ui.component.ShoppingItemRow
import io.github.karlobucic.shopping.core.ui.theme.GroupColors
import io.github.karlobucic.shopping.core.ui.theme.groupColors

@Composable
fun ListDetailScreen(
    viewModel: ListDetailViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val newItem by viewModel.newItem.collectAsStateWithLifecycle()
    val isConfirmingDelete by viewModel.isConfirmingDelete.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }
    Scaffold(
        topBar = {
            ListDetailTopBar(
                canDeleteBought = uiState.boughtItems.isNotEmpty(),
                onBack = onBack,
                onDeleteBought = viewModel::deleteBoughtItems,
                onDeleteList = viewModel::askToDeleteList,
                modifier = Modifier
                    .windowInsetsPadding(
                        ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                    )
                    .padding(start = ScreenPadding, top = 8.dp, end = ScreenPadding, bottom = 20.dp),
            )
        },
    ) { innerPadding ->
        uiState.group?.let { group ->
            ListDetailContent(
                uiState = uiState,
                group = group,
                onItemToggle = viewModel::toggleItem,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding(),
            ) {
                AddItemField(
                    name = newItem.name,
                    quantity = newItem.quantity,
                    defaultQuantity = newItem.defaultQuantity,
                    units = ItemUnit.entries.map { it.symbol },
                    selectedUnitIndex = newItem.unit.ordinal,
                    onNameChange = viewModel::changeNewItemName,
                    onQuantityChange = viewModel::changeNewItemQuantity,
                    onDecrease = viewModel::decreaseNewItemQuantity,
                    onIncrease = viewModel::increaseNewItemQuantity,
                    onUnitClick = { viewModel.changeNewItemUnit(ItemUnit.entries[it]) },
                    onAdd = viewModel::addNewItem,
                    isNameError = newItem.isNameError,
                )
            }
        }
    }
    if (isConfirmingDelete) {
        DeleteListDialog(
            listName = uiState.name,
            onConfirm = viewModel::deleteList,
            onDismiss = viewModel::cancelDeleteList,
        )
    }
}

@Composable
private fun ListDetailContent(
    uiState: ListDetailUiState,
    group: Group,
    onItemToggle: (ShoppingItem) -> Unit,
    modifier: Modifier = Modifier,
    addItemField: @Composable () -> Unit,
) {
    val colors = groupColors(group.colorIndex)
    val background = MaterialTheme.colorScheme.background
    LazyColumn(
        contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            ListDetailHeader(
                name = uiState.name,
                groupName = group.name,
                boughtCount = uiState.boughtItems.size,
                itemCount = uiState.itemCount,
                colors = colors,
            )
        }
        stickyHeader {
            Box(
                Modifier
                    .background(background)
                    .padding(vertical = 12.dp),
            ) {
                addItemField()
            }
        }
        if (uiState.itemCount == 0) {
            item { NoItemsMessage(colors) }
        }
        shoppingItems(uiState.itemsToBuy, colors, onItemToggle)
        if (uiState.boughtItems.isNotEmpty()) {
            item(key = "bought") {
                BoughtItemsLabel(
                    count = uiState.boughtItems.size,
                    modifier = Modifier
                        .animateItem()
                        .padding(top = 12.dp, bottom = 4.dp),
                )
            }
        }
        shoppingItems(uiState.boughtItems, colors, onItemToggle)
    }
}

private fun LazyListScope.shoppingItems(
    items: List<ShoppingItem>,
    colors: GroupColors,
    onToggle: (ShoppingItem) -> Unit,
) {
    items(items, key = { it.id }) { item ->
        ShoppingItemRow(
            name = item.name,
            quantity = item.quantity,
            unit = item.unit.symbol,
            isBought = item.isBought,
            colors = colors,
            onToggle = { onToggle(item) },
            modifier = Modifier.animateItem(),
        )
    }
}

private val ScreenPadding = 20.dp
