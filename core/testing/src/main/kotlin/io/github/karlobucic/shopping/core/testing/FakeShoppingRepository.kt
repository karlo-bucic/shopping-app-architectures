package io.github.karlobucic.shopping.core.testing

import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingList
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory [ShoppingRepository] that behaves like the Room implementation:
 * the same ordering, raw item counts and cascade delete of items.
 */
class FakeShoppingRepository(
    private val clock: () -> Long = { 0L },
) : ShoppingRepository {

    private data class State(
        val groups: List<Group> = emptyList(),
        val lists: List<ShoppingList> = emptyList(),
        val items: List<ShoppingItem> = emptyList(),
    )

    private val state = MutableStateFlow(State())
    private var nextGroupId = 1L
    private var nextListId = 1L
    private var nextItemId = 1L

    override fun observeGroups(): Flow<List<Group>> =
        state.map { it.groups.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { group -> group.name }) }

    override fun observeListSummaries(): Flow<List<ShoppingListSummary>> =
        state.map { current ->
            current.lists
                .map { list -> current.summaryOf(list) }
                .sortedWith(
                    compareBy<ShoppingListSummary, String>(String.CASE_INSENSITIVE_ORDER) { it.group.name }
                        .thenBy { it.list.createdAt },
                )
        }

    override fun observeListSummary(listId: Long): Flow<ShoppingListSummary?> =
        state.map { current -> current.lists.find { it.id == listId }?.let { current.summaryOf(it) } }

    override fun observeItems(listId: Long): Flow<List<ShoppingItem>> =
        state.map { current -> current.items.filter { it.listId == listId } }

    override suspend fun addGroup(name: String, colorIndex: Int): Long {
        val id = nextGroupId++
        state.update { it.copy(groups = it.groups + Group(id = id, name = name, colorIndex = colorIndex)) }
        return id
    }

    override suspend fun updateGroup(group: Group) {
        state.update { current ->
            current.copy(groups = current.groups.map { if (it.id == group.id) group else it })
        }
    }

    override suspend fun deleteGroup(groupId: Long) {
        state.update { current ->
            val listIds = current.lists.filter { it.groupId == groupId }.map { it.id }
            current.copy(
                groups = current.groups.filterNot { it.id == groupId },
                lists = current.lists.filterNot { it.id in listIds },
                items = current.items.filterNot { it.listId in listIds },
            )
        }
    }

    override suspend fun addList(name: String, groupId: Long): Long {
        require(state.value.groups.any { it.id == groupId }) { "Unknown group $groupId" }
        val id = nextListId++
        val list = ShoppingList(id = id, name = name, groupId = groupId, createdAt = clock())
        state.update { it.copy(lists = it.lists + list) }
        return id
    }

    override suspend fun deleteList(listId: Long) {
        state.update { current ->
            current.copy(
                lists = current.lists.filterNot { it.id == listId },
                items = current.items.filterNot { it.listId == listId },
            )
        }
    }

    override suspend fun addItem(listId: Long, name: String, quantity: Int, unit: ItemUnit): Long {
        require(state.value.lists.any { it.id == listId }) { "Unknown list $listId" }
        val id = nextItemId++
        val item = ShoppingItem(id = id, listId = listId, name = name, quantity = quantity, isBought = false, unit = unit)
        state.update { it.copy(items = it.items + item) }
        return id
    }

    override suspend fun updateItem(item: ShoppingItem) {
        state.update { current ->
            current.copy(items = current.items.map { if (it.id == item.id) item else it })
        }
    }

    override suspend fun deleteBoughtItems(listId: Long) {
        state.update { current ->
            current.copy(items = current.items.filterNot { it.listId == listId && it.isBought })
        }
    }

    private fun State.summaryOf(list: ShoppingList): ShoppingListSummary {
        val listItems = items.filter { it.listId == list.id }
        return ShoppingListSummary(
            list = list,
            group = groups.first { it.id == list.groupId },
            itemCount = listItems.size,
            boughtCount = listItems.count { it.isBought },
        )
    }
}
