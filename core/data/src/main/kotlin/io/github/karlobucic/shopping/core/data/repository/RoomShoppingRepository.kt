package io.github.karlobucic.shopping.core.data.repository

import io.github.karlobucic.shopping.core.data.local.GroupEntity
import io.github.karlobucic.shopping.core.data.local.ShoppingDatabase
import io.github.karlobucic.shopping.core.data.local.ShoppingItemEntity
import io.github.karlobucic.shopping.core.data.local.ShoppingListEntity
import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomShoppingRepository(
    database: ShoppingDatabase,
    private val clock: () -> Long = System::currentTimeMillis,
) : ShoppingRepository {

    private val groupDao = database.groupDao()
    private val listDao = database.shoppingListDao()
    private val itemDao = database.shoppingItemDao()

    override fun observeGroups(): Flow<List<Group>> =
        groupDao.observeAll().map { groups -> groups.map { it.toModel() } }

    override fun observeListSummaries(): Flow<List<ShoppingListSummary>> =
        listDao.observeSummaries().map { rows -> rows.map { it.toModel() } }

    override fun observeListSummary(listId: Long): Flow<ShoppingListSummary?> =
        listDao.observeSummary(listId).map { it?.toModel() }

    override fun observeItems(listId: Long): Flow<List<ShoppingItem>> =
        itemDao.observeByList(listId).map { items -> items.map { it.toModel() } }

    override suspend fun addGroup(name: String, colorIndex: Int): Long =
        groupDao.insert(GroupEntity(name = name, colorIndex = colorIndex))

    override suspend fun updateGroup(group: Group) =
        groupDao.update(group.toEntity())

    override suspend fun deleteGroup(groupId: Long) =
        groupDao.deleteWithLists(groupId)

    override suspend fun addList(name: String, groupId: Long): Long =
        listDao.insert(ShoppingListEntity(name = name, groupId = groupId, createdAt = clock()))

    override suspend fun deleteList(listId: Long) =
        listDao.delete(listId)

    override suspend fun addItem(listId: Long, name: String, quantity: Int, unit: ItemUnit): Long =
        itemDao.insert(ShoppingItemEntity(listId = listId, name = name, quantity = quantity, unit = unit))

    override suspend fun updateItem(item: ShoppingItem) =
        itemDao.update(item.toEntity())

    override suspend fun deleteBoughtItems(listId: Long) =
        itemDao.deleteBought(listId)
}
