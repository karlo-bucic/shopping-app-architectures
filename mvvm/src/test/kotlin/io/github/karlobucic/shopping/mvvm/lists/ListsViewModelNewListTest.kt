package io.github.karlobucic.shopping.mvvm.lists

import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListsViewModelNewListTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeShoppingRepository()

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val viewModel by lazy { ListsViewModel(repository) }

    @Before
    fun setUp() {
        viewModel.openNewList()
    }

    @Test
    fun `list without a group goes to the default group`() = runTest {
        viewModel.changeNewListName("  Ljekarna ")
        viewModel.saveNewList()

        assertEquals(listOf("Ostalo" to "Ljekarna"), savedLists())
        assertNull(viewModel.newList.value)
    }

    @Test
    fun `default group is added only once`() = runTest {
        viewModel.changeNewListName("Ljekarna")
        viewModel.saveNewList()
        viewModel.openNewList()
        viewModel.changeNewListName("Pošta")
        viewModel.saveNewList()

        assertEquals(listOf("Ostalo" to "Ljekarna", "Ostalo" to "Pošta"), savedLists())
        assertEquals(listOf("Ostalo"), groupNames())
    }

    @Test
    fun `list is saved to the selected group`() = runTest {
        val food = repository.addGroup("Hrana")

        viewModel.changeNewListName("Roštilj")
        viewModel.toggleNewListGroup(food)
        viewModel.saveNewList()

        assertEquals(listOf("Hrana" to "Roštilj"), savedLists())
    }

    @Test
    fun `new group is added together with the list`() = runTest {
        viewModel.changeNewListName("Bauhaus")
        viewModel.toggleNewGroup()
        viewModel.changeNewGroupName(" Alati ")
        viewModel.saveNewList()

        assertEquals(listOf("Alati" to "Bauhaus"), savedLists())
    }

    @Test
    fun `new group is saved with the chosen color`() = runTest {
        viewModel.changeNewListName("Bauhaus")
        viewModel.toggleNewGroup()
        viewModel.changeNewGroupName("Alati")
        viewModel.changeNewGroupColor(6)
        viewModel.saveNewList()

        assertEquals(6, savedColor("Alati"))
    }

    @Test
    fun `new group starts with the first color that no shown group has`() = runTest {
        repository.addList("Roštilj", repository.addGroup("Hrana", colorIndex = 0))
        repository.addList("Bauhaus", repository.addGroup("Alati", colorIndex = 2))
        repository.addGroup("Dom", colorIndex = 1)

        viewModel.openNewList()

        assertEquals(1, viewModel.newList.value?.newGroupColorIndex)
    }

    @Test
    fun `shown group keeps its color when it is picked by name`() = runTest {
        repository.addList("Roštilj", repository.addGroup("Hrana", colorIndex = 3))

        addListToNewGroup("Hrana", colorIndex = 6)

        assertEquals(3, savedColor("Hrana"))
    }

    @Test
    fun `group without lists takes the new color when it is used again`() = runTest {
        repository.addGroup("Hrana", colorIndex = 3)

        addListToNewGroup("Hrana", colorIndex = 6)

        assertEquals(6, savedColor("Hrana"))
        assertEquals(listOf("Hrana"), groupNames())
    }

    @Test
    fun `new group with an existing name reuses that group`() = runTest {
        repository.addGroup("Hrana")

        viewModel.changeNewListName("Roštilj")
        viewModel.toggleNewGroup()
        viewModel.changeNewGroupName("hrana ")
        viewModel.saveNewList()

        assertEquals(listOf("Hrana" to "Roštilj"), savedLists())
        assertEquals(listOf("Hrana"), groupNames())
    }

    @Test
    fun `blank list name is an error until it is changed`() = runTest {
        viewModel.changeNewListName("   ")
        viewModel.saveNewList()

        assertEquals(true, viewModel.newList.value?.isNameError)
        assertEquals(emptyList<Any>(), savedLists())

        viewModel.changeNewListName("R")

        assertEquals(false, viewModel.newList.value?.isNameError)
    }

    @Test
    fun `blank new group name is an error until it is changed`() = runTest {
        viewModel.changeNewListName("Roštilj")
        viewModel.toggleNewGroup()
        viewModel.saveNewList()

        assertEquals(true, viewModel.newList.value?.isNewGroupNameError)
        assertEquals(emptyList<Any>(), savedLists())

        viewModel.changeNewGroupName("H")

        assertEquals(false, viewModel.newList.value?.isNewGroupNameError)
    }

    @Test
    fun `existing and new group exclude each other`() {
        viewModel.toggleNewListGroup(1)
        viewModel.toggleNewGroup()
        assertEquals(NewListUiState(isNewGroup = true), viewModel.newList.value)

        viewModel.toggleNewListGroup(1)
        assertEquals(NewListUiState(selectedGroupId = 1), viewModel.newList.value)
    }

    @Test
    fun `second click on a group clears the choice`() {
        viewModel.toggleNewListGroup(1)
        viewModel.toggleNewListGroup(1)

        assertEquals(NewListUiState(), viewModel.newList.value)
    }

    @Test
    fun `filter is cleared when it would hide the new list`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val food = repository.addGroup("Hrana")
        repository.addList("Tjedna kupovina", food)
        viewModel.selectGroup(food)

        viewModel.changeNewListName("Roštilj")
        viewModel.toggleNewListGroup(food)
        viewModel.saveNewList()
        assertEquals(food, viewModel.uiState.value.selectedGroupId)

        viewModel.openNewList()
        viewModel.changeNewListName("Ljekarna")
        viewModel.saveNewList()
        assertNull(viewModel.uiState.value.selectedGroupId)
    }

    @Test
    fun `double click on save adds one list`() = runTest {
        viewModel.changeNewListName("Roštilj")
        viewModel.saveNewList()
        viewModel.saveNewList()

        assertEquals(1, savedLists().size)
    }

    @Test
    fun `closed form saves nothing`() = runTest {
        viewModel.changeNewListName("Roštilj")
        viewModel.closeNewList()
        viewModel.saveNewList()

        assertNull(viewModel.newList.value)
        assertEquals(emptyList<Any>(), savedLists())
    }

    private suspend fun savedLists(): List<Pair<String, String>> =
        repository.observeListSummaries().first().map { it.group.name to it.list.name }

    private fun addListToNewGroup(groupName: String, colorIndex: Int) {
        viewModel.changeNewListName("Tjedna kupovina")
        viewModel.toggleNewGroup()
        viewModel.changeNewGroupName(groupName)
        viewModel.changeNewGroupColor(colorIndex)
        viewModel.saveNewList()
    }

    private suspend fun savedColor(groupName: String): Int =
        repository.observeGroups().first().single { it.name == groupName }.colorIndex

    private suspend fun groupNames(): List<String> = repository.observeGroups().first().map { it.name }
}
