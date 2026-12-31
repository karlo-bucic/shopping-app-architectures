package io.github.karlobucic.shopping.core.data.repository

import io.github.karlobucic.shopping.core.data.local.ShoppingDatabase
import io.github.karlobucic.shopping.core.data.local.inMemoryDatabase
import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingList
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomShoppingRepositoryTest {

    private lateinit var database: ShoppingDatabase
    private lateinit var repository: RoomShoppingRepository

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        repository = RoomShoppingRepository(database, clock = { NOW })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `added group is observed as a model`() = runTest {
        val id = repository.addGroup("Hrana", colorIndex = 3)

        assertEquals(listOf(Group(id = id, name = "Hrana", colorIndex = 3)), repository.observeGroups().first())
    }

    @Test
    fun `added list gets the current time and its group in the summary`() = runTest {
        val groupId = repository.addGroup("Hrana", colorIndex = 3)
        val listId = repository.addList("Tjedna kupovina", groupId)
        repository.addItem(listId, "Mlijeko", quantity = 2)

        val expected = ShoppingListSummary(
            list = ShoppingList(id = listId, name = "Tjedna kupovina", groupId = groupId, createdAt = NOW),
            group = Group(id = groupId, name = "Hrana", colorIndex = 3),
            itemCount = 1,
            boughtCount = 0,
        )
        assertEquals(listOf(expected), repository.observeListSummaries().first())
        assertEquals(expected, repository.observeListSummary(listId).first())
    }

    @Test
    fun `added item is not bought and updates are persisted`() = runTest {
        val listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        val itemId = repository.addItem(listId, "Jaja", quantity = 6)

        val added = repository.observeItems(listId).first().single()
        assertEquals(ShoppingItem(id = itemId, listId = listId, name = "Jaja", quantity = 6, isBought = false), added)

        repository.updateItem(added.copy(quantity = 10, isBought = true))

        val updated = repository.observeItems(listId).first().single()
        assertEquals(added.copy(quantity = 10, isBought = true), updated)
    }

    @Test
    fun `item keeps its unit`() = runTest {
        val listId = repository.addList("Roštilj", repository.addGroup("Hrana"))
        repository.addItem(listId, "Meso", quantity = 500, unit = ItemUnit.GRAM)

        val added = repository.observeItems(listId).first().single()
        assertEquals(ItemUnit.GRAM, added.unit)

        repository.updateItem(added.copy(quantity = 1, unit = ItemUnit.KILOGRAM))

        assertEquals(ItemUnit.KILOGRAM, repository.observeItems(listId).first().single().unit)
    }

    @Test
    fun `deleteBoughtItems keeps items that are not bought`() = runTest {
        val listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        repository.addItem(listId, "Mlijeko", quantity = 1)
        val kruhId = repository.addItem(listId, "Kruh", quantity = 1)
        val kruh = repository.observeItems(listId).first().first { it.id == kruhId }
        repository.updateItem(kruh.copy(isBought = true))

        repository.deleteBoughtItems(listId)

        assertEquals(listOf("Mlijeko"), repository.observeItems(listId).first().map { it.name })
    }

    @Test
    fun `deleteList removes the list and its items`() = runTest {
        val listId = repository.addList("Roštilj", repository.addGroup("Hrana"))
        repository.addItem(listId, "Kobasice", quantity = 10)

        repository.deleteList(listId)

        assertNull(repository.observeListSummary(listId).first())
        assertEquals(emptyList<ShoppingItem>(), repository.observeItems(listId).first())
    }

    @Test
    fun `deleteGroup removes only its own lists and items`() = runTest {
        val food = repository.addGroup("Hrana")
        val groceries = repository.addList("Tjedna kupovina", food)
        repository.addItem(groceries, "Mlijeko", quantity = 1)
        val hardware = repository.addList("Bauhaus", repository.addGroup("Alati"))
        repository.addItem(hardware, "Vijci", quantity = 20)

        repository.deleteGroup(food)

        assertEquals(listOf("Alati"), repository.observeGroups().first().map { it.name })
        assertEquals(listOf("Bauhaus"), repository.observeListSummaries().first().map { it.list.name })
        assertEquals(emptyList<Any>(), repository.observeItems(groceries).first())
        assertEquals(1, repository.observeItems(hardware).first().size)
    }

    @Test
    fun `updateGroup changes the color`() = runTest {
        repository.addGroup("Hrana", colorIndex = 1)
        val group = repository.observeGroups().first().single()

        repository.updateGroup(group.copy(colorIndex = 4))

        assertEquals(listOf(group.copy(colorIndex = 4)), repository.observeGroups().first())
    }

    private companion object {
        const val NOW = 1_765_000_000_000L
    }
}
