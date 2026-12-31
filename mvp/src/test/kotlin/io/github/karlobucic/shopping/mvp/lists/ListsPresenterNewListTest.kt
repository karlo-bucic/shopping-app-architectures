package io.github.karlobucic.shopping.mvp.lists

import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ListsPresenterNewListTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val view = FakeListsView()
    private val repository = FakeShoppingRepository()

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val presenter by lazy { ListsPresenter(repository) }

    @Before
    fun setUp() {
        presenter.attach(view)
        presenter.openNewList()
    }

    @Test
    fun `list without a group goes to the default group`() = runTest {
        presenter.changeNewListName("  Ljekarna ")
        presenter.saveNewList()

        assertEquals(listOf("Ostalo" to "Ljekarna"), savedLists())
        assertNull(view.newList)
    }

    @Test
    fun `default group is added only once`() = runTest {
        presenter.changeNewListName("Ljekarna")
        presenter.saveNewList()
        presenter.openNewList()
        presenter.changeNewListName("Pošta")
        presenter.saveNewList()

        assertEquals(listOf("Ostalo" to "Ljekarna", "Ostalo" to "Pošta"), savedLists())
        assertEquals(listOf("Ostalo"), groupNames())
    }

    @Test
    fun `list is saved to the selected group`() = runTest {
        val food = repository.addGroup("Hrana")

        presenter.changeNewListName("Roštilj")
        presenter.toggleNewListGroup(food)
        presenter.saveNewList()

        assertEquals(listOf("Hrana" to "Roštilj"), savedLists())
    }

    @Test
    fun `new group is added together with the list`() = runTest {
        presenter.changeNewListName("Bauhaus")
        presenter.toggleNewGroup()
        presenter.changeNewGroupName(" Alati ")
        presenter.saveNewList()

        assertEquals(listOf("Alati" to "Bauhaus"), savedLists())
    }

    @Test
    fun `new group is saved with the chosen color`() = runTest {
        presenter.changeNewListName("Bauhaus")
        presenter.toggleNewGroup()
        presenter.changeNewGroupName("Alati")
        presenter.changeNewGroupColor(6)
        presenter.saveNewList()

        assertEquals(6, savedColor("Alati"))
    }

    @Test
    fun `new group starts with the first color that no shown group has`() = runTest {
        repository.addList("Roštilj", repository.addGroup("Hrana", colorIndex = 0))
        repository.addList("Bauhaus", repository.addGroup("Alati", colorIndex = 2))
        repository.addGroup("Dom", colorIndex = 1)

        presenter.openNewList()

        assertEquals(1, view.newList?.newGroupColorIndex)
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

        presenter.changeNewListName("Roštilj")
        presenter.toggleNewGroup()
        presenter.changeNewGroupName("hrana ")
        presenter.saveNewList()

        assertEquals(listOf("Hrana" to "Roštilj"), savedLists())
        assertEquals(listOf("Hrana"), groupNames())
    }

    @Test
    fun `blank list name is an error until it is changed`() = runTest {
        presenter.changeNewListName("   ")
        presenter.saveNewList()

        assertEquals(true, view.newList?.isNameError)
        assertEquals(emptyList<Any>(), savedLists())

        presenter.changeNewListName("R")

        assertEquals(false, view.newList?.isNameError)
    }

    @Test
    fun `blank new group name is an error until it is changed`() = runTest {
        presenter.changeNewListName("Roštilj")
        presenter.toggleNewGroup()
        presenter.saveNewList()

        assertEquals(true, view.newList?.isNewGroupNameError)
        assertEquals(emptyList<Any>(), savedLists())

        presenter.changeNewGroupName("H")

        assertEquals(false, view.newList?.isNewGroupNameError)
    }

    @Test
    fun `existing and new group exclude each other`() {
        presenter.toggleNewListGroup(1)
        presenter.toggleNewGroup()
        assertEquals(NewListInput(isNewGroup = true), view.newList)

        presenter.toggleNewListGroup(1)
        assertEquals(NewListInput(selectedGroupId = 1), view.newList)
    }

    @Test
    fun `second click on a group clears the choice`() {
        presenter.toggleNewListGroup(1)
        presenter.toggleNewListGroup(1)

        assertEquals(NewListInput(), view.newList)
    }

    @Test
    fun `filter is cleared when it would hide the new list`() = runTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Tjedna kupovina", food)
        presenter.selectGroup(food)

        presenter.changeNewListName("Roštilj")
        presenter.toggleNewListGroup(food)
        presenter.saveNewList()
        assertEquals(food, view.content?.selectedGroupId)

        presenter.openNewList()
        presenter.changeNewListName("Ljekarna")
        presenter.saveNewList()
        assertNull(view.content?.selectedGroupId)
    }

    @Test
    fun `double click on save adds one list`() = runTest {
        presenter.changeNewListName("Roštilj")
        presenter.saveNewList()
        presenter.saveNewList()

        assertEquals(1, savedLists().size)
    }

    @Test
    fun `closed form saves nothing`() = runTest {
        presenter.changeNewListName("Roštilj")
        presenter.closeNewList()
        presenter.saveNewList()

        assertNull(view.newList)
        assertEquals(emptyList<Any>(), savedLists())
    }

    @Test
    fun `list is saved even when the view goes away at once`() = runTest {
        presenter.changeNewListName("Roštilj")
        presenter.saveNewList()
        presenter.detach()

        assertEquals(listOf("Ostalo" to "Roštilj"), savedLists())
    }

    private suspend fun savedLists(): List<Pair<String, String>> =
        repository.observeListSummaries().first().map { it.group.name to it.list.name }

    private fun addListToNewGroup(groupName: String, colorIndex: Int) {
        presenter.changeNewListName("Tjedna kupovina")
        presenter.toggleNewGroup()
        presenter.changeNewGroupName(groupName)
        presenter.changeNewGroupColor(colorIndex)
        presenter.saveNewList()
    }

    private suspend fun savedColor(groupName: String): Int =
        repository.observeGroups().first().single { it.name == groupName }.colorIndex

    private suspend fun groupNames(): List<String> = repository.observeGroups().first().map { it.name }
}
