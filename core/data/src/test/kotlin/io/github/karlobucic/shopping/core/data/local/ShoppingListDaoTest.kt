package io.github.karlobucic.shopping.core.data.local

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
class ShoppingListDaoTest {

    private lateinit var database: ShoppingDatabase
    private lateinit var listDao: ShoppingListDao
    private lateinit var itemDao: ShoppingItemDao

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        listDao = database.shoppingListDao()
        itemDao = database.shoppingItemDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `summary counts all items and bought items`() = runTest {
        val groupId = insertGroup("Hrana")
        val listId = insertList("Tjedna kupovina", groupId, createdAt = 100)
        insertItem(listId, "Mlijeko", isBought = true)
        insertItem(listId, "Kruh")
        insertItem(listId, "Jaja")

        val summary = listDao.observeSummary(listId).first()

        val expected = ShoppingListSummaryRow(
            id = listId,
            name = "Tjedna kupovina",
            createdAt = 100,
            groupId = groupId,
            groupName = "Hrana",
            groupColorIndex = 0,
            itemCount = 3,
            boughtCount = 1,
        )
        assertEquals(expected, summary)
    }

    @Test
    fun `summary of an empty list has zero counts`() = runTest {
        val listId = insertList("Ljekarna", insertGroup("Ostalo"))

        val summary = listDao.observeSummary(listId).first()

        assertEquals(0, summary?.itemCount)
        assertEquals(0, summary?.boughtCount)
    }

    @Test
    fun `summary of a missing list is null`() = runTest {
        assertNull(listDao.observeSummary(listId = 42).first())
    }

    @Test
    fun `summaries are sorted by group name and then by creation time`() = runTest {
        val tools = insertGroup("Alati")
        val food = insertGroup("Hrana")
        insertList("Roštilj", food, createdAt = 200)
        insertList("Tjedna kupovina", food, createdAt = 100)
        insertList("Bauhaus", tools, createdAt = 300)

        val names = listDao.observeSummaries().first().map { it.name }

        assertEquals(listOf("Bauhaus", "Tjedna kupovina", "Roštilj"), names)
    }

    @Test
    fun `deleting a list deletes only its own items`() = runTest {
        val groupId = insertGroup("Hrana")
        val listId = insertList("Tjedna kupovina", groupId)
        val otherListId = insertList("Roštilj", groupId)
        insertItem(listId, "Mlijeko")
        insertItem(listId, "Kruh")
        insertItem(otherListId, "Kobasice")

        listDao.delete(listId)

        assertNull(listDao.observeSummary(listId).first())
        assertEquals(emptyList<ShoppingItemEntity>(), itemDao.observeByList(listId).first())
        assertEquals(1, itemDao.observeByList(otherListId).first().size)
    }

    private suspend fun insertGroup(name: String): Long =
        database.groupDao().insert(GroupEntity(name = name))

    private suspend fun insertList(name: String, groupId: Long, createdAt: Long = 0): Long =
        listDao.insert(ShoppingListEntity(name = name, groupId = groupId, createdAt = createdAt))

    private suspend fun insertItem(listId: Long, name: String, isBought: Boolean = false): Long =
        itemDao.insert(ShoppingItemEntity(listId = listId, name = name, quantity = 1, isBought = isBought))
}
