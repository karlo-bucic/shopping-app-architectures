package io.github.karlobucic.shopping.core.data.repository

import io.github.karlobucic.shopping.core.data.local.GroupEntity
import io.github.karlobucic.shopping.core.data.local.ShoppingItemEntity
import io.github.karlobucic.shopping.core.data.local.ShoppingListSummaryRow
import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingList
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary

internal fun GroupEntity.toModel() = Group(id = id, name = name, colorIndex = colorIndex)

internal fun Group.toEntity() = GroupEntity(id = id, name = name, colorIndex = colorIndex)

internal fun ShoppingItemEntity.toModel() = ShoppingItem(
    id = id,
    listId = listId,
    name = name,
    quantity = quantity,
    isBought = isBought,
    unit = unit,
)

internal fun ShoppingItem.toEntity() = ShoppingItemEntity(
    id = id,
    listId = listId,
    name = name,
    quantity = quantity,
    isBought = isBought,
    unit = unit,
)

internal fun ShoppingListSummaryRow.toModel() = ShoppingListSummary(
    list = ShoppingList(id = id, name = name, groupId = groupId, createdAt = createdAt),
    group = Group(id = groupId, name = groupName, colorIndex = groupColorIndex),
    itemCount = itemCount,
    boughtCount = boughtCount,
)
