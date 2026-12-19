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
class GroupDaoTest {

    private lateinit var database: ShoppingDatabase
    private lateinit var dao: GroupDao

    @Before
    fun setUp() {
        database = inMemoryDatabase()
        dao = database.groupDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `insert returns the generated id`() = runTest {
        val id = dao.insert(GroupEntity(name = "Hrana"))

        assertEquals(listOf(GroupEntity(id = id, name = "Hrana")), dao.observeAll().first())
    }

    @Test
    fun `groups are sorted by name ignoring case`() = runTest {
        dao.insert(GroupEntity(name = "ostalo"))
        dao.insert(GroupEntity(name = "Hrana"))
        dao.insert(GroupEntity(name = "alati"))

        val names = dao.observeAll().first().map { it.name }

        assertEquals(listOf("alati", "Hrana", "ostalo"), names)
    }
}
