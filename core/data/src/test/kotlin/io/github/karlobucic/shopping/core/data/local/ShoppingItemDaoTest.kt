package io.github.karlobucic.shopping.core.data.local

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShoppingItemDaoTest {

    private lateinit var database: ShoppingDatabase
    private lateinit var dao: ShoppingItemDao
    private var listId = 0L
    private var otherListId = 0L

    @Before
    fun setUp() = runTest {
        database = inMemoryDatabase()
        dao = database.shoppingItemDao()
        val groupId = database.groupDao().insert(GroupEntity(name = "Hrana"))
        listId = database.shoppingListDao().insert(ShoppingListEntity(name = "Tjedna kupovina", groupId = groupId, createdAt = 0))
        otherListId = database.shoppingListDao().insert(ShoppingListEntity(name = "Roštilj", groupId = groupId, createdAt = 0))
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `items of a list are returned in insertion order`() = runTest {
        dao.insert(ShoppingItemEntity(listId = listId, name = "Mlijeko", quantity = 2))
        dao.insert(ShoppingItemEntity(listId = otherListId, name = "Kobasice", quantity = 1))
        dao.insert(ShoppingItemEntity(listId = listId, name = "Kruh", quantity = 1))

        val names = dao.observeByList(listId).first().map { it.name }

        assertEquals(listOf("Mlijeko", "Kruh"), names)
    }

    @Test
    fun `update changes quantity and bought flag`() = runTest {
        val id = dao.insert(ShoppingItemEntity(listId = listId, name = "Jaja", quantity = 6))

        dao.update(ShoppingItemEntity(id = id, listId = listId, name = "Jaja", quantity = 10, isBought = true))

        val item = dao.observeByList(listId).first().single()
        assertEquals(10, item.quantity)
        assertEquals(true, item.isBought)
    }

    @Test
    fun `deleteBought removes only bought items of the given list`() = runTest {
        dao.insert(ShoppingItemEntity(listId = listId, name = "Mlijeko", quantity = 1, isBought = true))
        dao.insert(ShoppingItemEntity(listId = listId, name = "Kruh", quantity = 1))
        dao.insert(ShoppingItemEntity(listId = otherListId, name = "Kobasice", quantity = 1, isBought = true))

        dao.deleteBought(listId)

        assertEquals(listOf("Kruh"), dao.observeByList(listId).first().map { it.name })
        assertEquals(listOf("Kobasice"), dao.observeByList(otherListId).first().map { it.name })
    }
}
