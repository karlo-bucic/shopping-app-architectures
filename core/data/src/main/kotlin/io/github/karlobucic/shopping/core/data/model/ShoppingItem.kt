package io.github.karlobucic.shopping.core.data.model

data class ShoppingItem(
    val id: Long,
    val listId: Long,
    val name: String,
    val quantity: Int,
    val isBought: Boolean,
    val unit: ItemUnit = ItemUnit.PIECE,
)
