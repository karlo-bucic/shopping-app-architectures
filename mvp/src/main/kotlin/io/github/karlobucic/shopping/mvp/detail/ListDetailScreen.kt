package io.github.karlobucic.shopping.mvp.detail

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import io.github.karlobucic.shopping.mvp.base.AttachView

@Composable
fun ListDetailScreen(
    presenter: ListDetailContract.Presenter,
    onClose: () -> Unit,
) {
    val currentOnClose by rememberUpdatedState(onClose)
    val view = remember { ListDetailViewState(onClose = { currentOnClose() }) }
    AttachView(presenter, view)

    val newItem = view.newItem
    Scaffold(
        topBar = {
            ListDetailTopBar(
                canDeleteBought = view.list?.boughtItems.orEmpty().isNotEmpty(),
                onBack = presenter::goBack,
                onDeleteBought = presenter::deleteBoughtItems,
                onDeleteList = presenter::askToDeleteList,
                modifier = Modifier
                    .windowInsetsPadding(
                        ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                    )
                    .padding(start = ScreenPadding, top = 8.dp, end = ScreenPadding, bottom = 20.dp),
            )
        },
    ) { innerPadding ->
        view.list?.let { list ->
            ListDetailContent(
                list = list,
                onItemToggle = presenter::toggleItem,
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
                    onNameChange = presenter::changeNewItemName,
                    onQuantityChange = presenter::changeNewItemQuantity,
                    onDecrease = presenter::decreaseNewItemQuantity,
                    onIncrease = presenter::increaseNewItemQuantity,
                    onUnitClick = { presenter.changeNewItemUnit(ItemUnit.entries[it]) },
                    onAdd = presenter::addNewItem,
                    isNameError = newItem.isNameError,
                )
            }
        }
    }
    if (view.isConfirmingDelete) {
        DeleteListDialog(
            listName = view.list?.name.orEmpty(),
            onConfirm = presenter::deleteList,
            onDismiss = presenter::cancelDeleteList,
        )
    }
}

@Composable
private fun ListDetailContent(
    list: ListDetail,
    onItemToggle: (ShoppingItem) -> Unit,
    modifier: Modifier = Modifier,
    addItemField: @Composable () -> Unit,
) {
    val colors = groupColors(list.group.colorIndex)
    val background = MaterialTheme.colorScheme.background
    LazyColumn(
        contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            ListDetailHeader(
                name = list.name,
                groupName = list.group.name,
                boughtCount = list.boughtItems.size,
                itemCount = list.itemCount,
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
        if (list.itemCount == 0) {
            item { NoItemsMessage(colors) }
        }
        shoppingItems(list.itemsToBuy, colors, onItemToggle)
        if (list.boughtItems.isNotEmpty()) {
            item(key = "bought") {
                BoughtItemsLabel(
                    count = list.boughtItems.size,
                    modifier = Modifier
                        .animateItem()
                        .padding(top = 12.dp, bottom = 4.dp),
                )
            }
        }
        shoppingItems(list.boughtItems, colors, onItemToggle)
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
