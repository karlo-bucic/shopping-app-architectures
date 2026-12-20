package io.github.karlobucic.shopping.mvvm.detail

import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ShoppingItem

/** [group] is null until the list is loaded. */
data class ListDetailUiState(
    val name: String = "",
    val group: Group? = null,
    val itemsToBuy: List<ShoppingItem> = emptyList(),
    val boughtItems: List<ShoppingItem> = emptyList(),
)
