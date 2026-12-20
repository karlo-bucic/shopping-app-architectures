package io.github.karlobucic.shopping.mvvm.detail

import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeShoppingRepository()
    private var listId = 0L

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val viewModel by lazy { ListDetailViewModel(listId, repository) }
    private val uiState get() = viewModel.uiState.value

    @Test
    fun `list is shown with its group and items`() = runViewModelTest {
        repository.addItem(listId, "Mlijeko", quantity = 2)
        val otherListId = repository.addList("Roštilj", repository.addGroup("Ostalo"))
        repository.addItem(otherListId, "Ugljen", quantity = 1)

        assertEquals("Tjedna kupovina", uiState.name)
        assertEquals("Hrana", uiState.group?.name)
        assertEquals(listOf("Mlijeko" to 2), uiState.itemsToBuy.map { it.name to it.quantity })
    }

    @Test
    fun `bought item moves to the bought items`() = runViewModelTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)

        viewModel.toggleItem(uiState.itemsToBuy.first())

        assertEquals(listOf("Kruh"), uiState.itemsToBuy.names())
        assertEquals(listOf("Mlijeko"), uiState.boughtItems.names())
    }

    @Test
    fun `second toggle returns the item to its old place`() = runViewModelTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)
        viewModel.toggleItem(uiState.itemsToBuy.first())

        viewModel.toggleItem(uiState.boughtItems.single())

        assertEquals(listOf("Mlijeko", "Kruh"), uiState.itemsToBuy.names())
        assertEquals(emptyList<String>(), uiState.boughtItems.names())
    }

    @Test
    fun `deleting bought items keeps the rest`() = runViewModelTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)
        viewModel.toggleItem(uiState.itemsToBuy.first())

        viewModel.deleteBoughtItems()

        assertEquals(listOf("Kruh"), uiState.itemsToBuy.names())
        assertEquals(emptyList<String>(), uiState.boughtItems.names())
    }

    @Test
    fun `list is deleted only after it is confirmed`() = runViewModelTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)

        viewModel.askToDeleteList()
        assertEquals(true, viewModel.isConfirmingDelete.value)
        assertEquals(false, uiState.isDeleted)

        viewModel.deleteList()
        assertEquals(false, viewModel.isConfirmingDelete.value)
        assertEquals(ListDetailUiState(isDeleted = true), uiState)
    }

    @Test
    fun `cancelled delete keeps the list`() = runViewModelTest {
        viewModel.askToDeleteList()
        viewModel.cancelDeleteList()

        assertEquals(false, viewModel.isConfirmingDelete.value)
        assertEquals(false, uiState.isDeleted)
    }

    private fun List<ShoppingItem>.names(): List<String> = map { it.name }

    private fun runViewModelTest(body: suspend TestScope.() -> Unit) = runTest {
        listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        body()
    }
}
