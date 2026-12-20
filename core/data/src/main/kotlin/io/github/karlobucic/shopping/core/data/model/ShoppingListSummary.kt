package io.github.karlobucic.shopping.core.data.model

/**
 * A shopping list together with its group and item counts.
 *
 * The counts are raw numbers only. Rules such as "a list is complete when
 * every item is bought" belong to each architecture, not to the data layer.
 */
data class ShoppingListSummary(
    val list: ShoppingList,
    val group: Group,
    val itemCount: Int,
    val boughtCount: Int,
)
