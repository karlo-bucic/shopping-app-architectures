package io.github.karlobucic.shopping.mvvm.detail

import io.github.karlobucic.shopping.core.data.model.ItemUnit

/** [quantity] is null while its field is empty, and [defaultQuantity] is used in its place. */
data class NewItemUiState(
    val name: String = "",
    val quantity: Int? = 1,
    val isNameError: Boolean = false,
    val unit: ItemUnit = ItemUnit.PIECE,
) {
    val defaultQuantity: Int get() = unit.step
}
