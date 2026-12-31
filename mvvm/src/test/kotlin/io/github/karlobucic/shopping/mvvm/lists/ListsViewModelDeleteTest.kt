package io.github.karlobucic.shopping.mvvm.lists

import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ListsViewModelDeleteTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeShoppingRepository()

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val viewModel by lazy { ListsViewModel(repository) }

    @Test
    fun `list is deleted only after it is confirmed`() = runTest {
        val food = repository.addGroup("Hrana")
        val listId = repository.addList("Roštilj", food)
        repository.addList("Tjedna kupovina", food)

        viewModel.askToDeleteList(ListItem(listId, "Roštilj", boughtCount = 0, itemCount = 0, isCompleted = false))
        assertEquals(DeleteRequest.OfList(listId, "Roštilj"), viewModel.deleteRequest.value)
        assertEquals(listOf("Roštilj", "Tjedna kupovina"), listNames())

        viewModel.confirmDelete()
        assertNull(viewModel.deleteRequest.value)
        assertEquals(listOf("Tjedna kupovina"), listNames())
    }

    @Test
    fun `group is deleted with its lists after it is confirmed`() = runTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Roštilj", food)
        repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))

        viewModel.askToDeleteGroup(Group(food, "Hrana"))
        assertEquals(DeleteRequest.OfGroup(food, "Hrana", listCount = 2), viewModel.deleteRequest.value)
        assertEquals(3, listNames().size)

        viewModel.confirmDelete()
        assertNull(viewModel.deleteRequest.value)
        assertEquals(listOf("Bauhaus"), listNames())
        assertEquals(listOf("Alati"), repository.observeGroups().first().map { it.name })
    }

    @Test
    fun `cancelled delete keeps everything`() = runTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Roštilj", food)

        viewModel.askToDeleteGroup(Group(food, "Hrana"))
        viewModel.cancelDelete()
        viewModel.confirmDelete()

        assertNull(viewModel.deleteRequest.value)
        assertEquals(listOf("Roštilj"), listNames())
    }

    private suspend fun listNames(): List<String> = repository.observeListSummaries().first().map { it.list.name }
}
