package io.github.karlobucic.shopping.mvp.lists

import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ListsPresenterTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val view = FakeListsView()
    private val repository = FakeShoppingRepository()

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val presenter by lazy { ListsPresenter(repository) }

    @Test
    fun `lists are shown under their groups`() = runPresenterTest {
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
    fun `group without lists is not shown`() = runPresenterTest {
        repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        repository.addGroup("Alati")

        assertEquals(listOf("Hrana"), view.content?.groups?.map { it.name })
        assertEquals(setOf("Hrana"), shownLists().keys)
    }

    @Test
    fun `list is completed only when all items are bought`() = runPresenterTest {
        val listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)

        buyItem(listId, "Mlijeko")
        assertEquals(ListItem(listId, "Tjedna kupovina", 1, 2, isCompleted = false), shownItem())

        buyItem(listId, "Kruh")
        assertEquals(ListItem(listId, "Tjedna kupovina", 2, 2, isCompleted = true), shownItem())
    }

    @Test
    fun `empty list is not completed`() = runPresenterTest {
        val listId = repository.addList("Ljekarna", repository.addGroup("Ostalo"))

        assertEquals(ListItem(listId, "Ljekarna", 0, 0, isCompleted = false), shownItem())
    }

    @Test
    fun `filter shows one group and keeps the other filter options`() = runPresenterTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))

        presenter.selectGroup(food)

        assertEquals(mapOf("Hrana" to listOf("Tjedna kupovina")), shownLists())
        assertEquals(food, view.content?.selectedGroupId)
        assertEquals(listOf("Alati", "Hrana"), view.content?.groups?.map { it.name })
    }

    @Test
    fun `clearing the filter shows all groups again`() = runPresenterTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))
        presenter.selectGroup(food)

        presenter.selectGroup(null)

        assertEquals(setOf("Alati", "Hrana"), shownLists().keys)
    }

    @Test
    fun `filter falls back to all groups when its last list is deleted`() = runPresenterTest {
        val food = repository.addGroup("Hrana")
        val listId = repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))
        presenter.selectGroup(food)

        repository.deleteList(listId)

        assertNull(view.content?.selectedGroupId)
        assertEquals(setOf("Alati"), shownLists().keys)
    }

    @Test
    fun `lists are empty only after they are loaded`() = runTest {
        assertEquals(false, view.isEmpty)

        presenter.attach(view)
        assertEquals(true, view.isEmpty)

        repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        assertEquals(false, view.isEmpty)
    }

    @Test
    fun `clicked list is opened`() = runPresenterTest {
        presenter.clickList(7)

        assertEquals(listOf(7L), view.openedLists)
    }

    @Test
    fun `new view after a rotation shows the same state`() = runPresenterTest {
        val food = repository.addGroup("Hrana")
        repository.addList("Tjedna kupovina", food)
        repository.addList("Bauhaus", repository.addGroup("Alati"))
        presenter.selectGroup(food)
        presenter.openNewList()
        presenter.changeNewListName("Roštilj")
        presenter.askToDeleteGroup(Group(food, "Hrana"))
        presenter.detach()

        val newView = FakeListsView()
        presenter.attach(newView)

        assertEquals(food, newView.content?.selectedGroupId)
        assertEquals("Roštilj", newView.newList?.name)
        assertEquals(DeleteRequest.OfGroup(food, "Hrana", listCount = 1), newView.deleteRequest)
    }

    @Test
    fun `detached view is left alone until it is attached again`() = runPresenterTest {
        presenter.detach()
        repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        assertNull(view.content)

        presenter.attach(view)
        assertEquals(setOf("Hrana"), shownLists().keys)
    }

    private fun shownLists(): Map<String, List<String>> =
        view.content?.sections.orEmpty().associate { section -> section.group.name to section.lists.map { it.name } }

    private fun shownItem(): ListItem = view.content!!.sections.single().lists.single()

    private suspend fun buyItem(listId: Long, name: String) {
        val item = repository.observeItems(listId).first().single { it.name == name }
        repository.updateItem(item.copy(isBought = true))
    }

    private fun runPresenterTest(body: suspend TestScope.() -> Unit) = runTest {
        presenter.attach(view)
        body()
    }
}
