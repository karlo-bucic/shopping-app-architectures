package io.github.karlobucic.shopping.mvvm.lists

import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeShoppingRepository()

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val viewModel by lazy { ListsViewModel(repository) }

    @Test
    fun `lists are shown under their groups`() = runViewModelTest {
        val food = repository.addGroup("Hrana")
        val tools = repository.addGroup("Alati")
        repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", tools)
        repository.addList("Roštilj", food)

        assertEquals(
            mapOf("Alati" to listOf("Bauhaus"), "Hrana" to listOf("Tjedna kupovina", "Roštilj")),
            shownLists(),
        )
    }

    @Test
    fun `group without lists is not shown`() = runViewModelTest {
        repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        repository.addGroup("Alati")

        assertEquals(listOf("Hrana"), viewModel.uiState.value.groups.map { it.name })
        assertEquals(setOf("Hrana"), shownLists().keys)
    }

    @Test
    fun `list is completed only when all items are bought`() = runViewModelTest {
        val listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)

        buyItem(listId, "Mlijeko")
        assertEquals(ListItem(listId, "Tjedna kupovina", 1, 2, isCompleted = false), shownItem())

        buyItem(listId, "Kruh")
        assertEquals(ListItem(listId, "Tjedna kupovina", 2, 2, isCompleted = true), shownItem())
    }

    @Test
    fun `empty list is not completed`() = runViewModelTest {
        val listId = repository.addList("Ljekarna", repository.addGroup("Ostalo"))

        assertEquals(ListItem(listId, "Ljekarna", 0, 0, isCompleted = false), shownItem())
    }

    @Test
    fun `filter shows one group and keeps the other filter options`() = runViewModelTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))

        viewModel.selectGroup(food)

        assertEquals(mapOf("Hrana" to listOf("Tjedna kupovina")), shownLists())
        assertEquals(food, viewModel.uiState.value.selectedGroupId)
        assertEquals(listOf("Alati", "Hrana"), viewModel.uiState.value.groups.map { it.name })
    }

    @Test
    fun `clearing the filter shows all groups again`() = runViewModelTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))
        viewModel.selectGroup(food)

        viewModel.selectGroup(null)

        assertEquals(setOf("Alati", "Hrana"), shownLists().keys)
    }

    @Test
    fun `filter falls back to all groups when its last list is deleted`() = runViewModelTest {
        val food = repository.addGroup("Hrana")
        val listId = repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))
        viewModel.selectGroup(food)

        repository.deleteList(listId)

        assertNull(viewModel.uiState.value.selectedGroupId)
        assertEquals(setOf("Alati"), shownLists().keys)
    }

    @Test
    fun `lists are empty only after they are loaded`() = runTest {
        assertEquals(false, viewModel.uiState.value.isEmpty)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        assertEquals(true, viewModel.uiState.value.isEmpty)

        repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        assertEquals(false, viewModel.uiState.value.isEmpty)
    }

    private fun shownLists(): Map<String, List<String>> =
        viewModel.uiState.value.sections.associate { section -> section.group.name to section.lists.map { it.name } }

    private fun shownItem(): ListItem = viewModel.uiState.value.sections.single().lists.single()

    private suspend fun buyItem(listId: Long, name: String) {
        val item = repository.observeItems(listId).first().single { it.name == name }
        repository.updateItem(item.copy(isBought = true))
    }

    private fun runViewModelTest(body: suspend TestScope.() -> Unit) = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        body()
    }
}
