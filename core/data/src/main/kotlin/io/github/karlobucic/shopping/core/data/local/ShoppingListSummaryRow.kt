package io.github.karlobucic.shopping.core.data.local

internal data class ShoppingListSummaryRow(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val groupId: Long,
    val groupName: String,
    val groupColorIndex: Int,
    val itemCount: Int,
    val boughtCount: Int,
)
