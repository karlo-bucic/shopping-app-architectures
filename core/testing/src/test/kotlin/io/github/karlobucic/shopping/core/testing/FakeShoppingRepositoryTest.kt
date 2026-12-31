package io.github.karlobucic.shopping.core.testing

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FakeShoppingRepositoryTest {

    private var now = 0L
    private val repository = FakeShoppingRepository(clock = { now })

    @Test
    fun `groups are sorted by name ignoring case`() = runTest {
        repository.addGroup("ostalo")
        repository.addGroup("Hrana")
        repository.addGroup("alati")

        val names = repository.observeGroups().first().map { it.name }

        assertEquals(listOf("alati", "Hrana", "ostalo"), names)
    }

    @Test
    fun `summaries are sorted by group name and then by creation time`() = runTest {
        val tools = repository.addGroup("Alati")
        val food = repository.addGroup("Hrana")
        now = 200
        repository.addList("Roštilj", food)
        now = 100
        repository.addList("Tjedna kupovina", food)
        now = 300
        repository.addList("Bauhaus", tools)

        val names = repository.observeListSummaries().first().map { it.list.name }

        assertEquals(listOf("Bauhaus", "Tjedna kupovina", "Roštilj"), names)
    }

    @Test
    fun `summary counts all items and bought items`() = runTest {
        val listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        repository.addItem(listId, "Mlijeko", quantity = 2)
        repository.addItem(listId, "Kruh", quantity = 1)
        val mlijeko = repository.observeItems(listId).first().first()
        repository.updateItem(mlijeko.copy(isBought = true))

        val summary = repository.observeListSummary(listId).first()

        assertEquals(2, summary?.itemCount)
        assertEquals(1, summary?.boughtCount)
        assertEquals("Hrana", summary?.group?.name)
    }

    @Test
    fun `deleteBoughtItems keeps items that are not bought`() = runTest {
        val listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)
        val kruh = repository.observeItems(listId).first().last()
        repository.updateItem(kruh.copy(isBought = true))

        repository.deleteBoughtItems(listId)

        assertEquals(listOf("Mlijeko"), repository.observeItems(listId).first().map { it.name })
    }

    @Test
    fun `deleteList removes the list and only its own items`() = runTest {
        val groupId = repository.addGroup("Hrana")
        val listId = repository.addList("Tjedna kupovina", groupId)
        val otherListId = repository.addList("Roštilj", groupId)
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(otherListId, "Kobasice", quantity = 10)

        repository.deleteList(listId)

        assertNull(repository.observeListSummary(listId).first())
        assertEquals(emptyList<Any>(), repository.observeItems(listId).first())
        assertEquals(listOf("Kobasice"), repository.observeItems(otherListId).first().map { it.name })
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
}
