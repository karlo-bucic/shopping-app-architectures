package io.github.karlobucic.shopping.mvp.detail

import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem

data class ListDetail(
    val name: String,
    val group: Group,
    val itemsToBuy: List<ShoppingItem>,
    val boughtItems: List<ShoppingItem>,
) {
    val itemCount: Int get() = itemsToBuy.size + boughtItems.size
}

/**
 * What the user has entered for a new item.
 * [quantity] is null while its field is empty, and [defaultQuantity] is used in its place.
 */
data class NewItemInput(
    val name: String = "",
    val quantity: Int? = 1,
    val isNameError: Boolean = false,
    val unit: ItemUnit = ItemUnit.PIECE,
) {
    val defaultQuantity: Int get() = unit.step
}
