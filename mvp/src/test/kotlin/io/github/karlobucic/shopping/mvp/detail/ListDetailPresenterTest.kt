package io.github.karlobucic.shopping.mvp.detail

import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ListDetailPresenterTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val view = FakeListDetailView()
    private val repository = FakeShoppingRepository()
    private var listId = 0L

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val presenter by lazy { ListDetailPresenter(listId, repository) }
    private val list get() = view.list!!

    @Test
    fun `list is shown with its group and items`() = runPresenterTest {
        repository.addItem(listId, "Mlijeko", quantity = 2)
        val otherListId = repository.addList("Roštilj", repository.addGroup("Ostalo"))
        repository.addItem(otherListId, "Ugljen", quantity = 1)

        assertEquals("Tjedna kupovina", list.name)
        assertEquals("Hrana", list.group.name)
        assertEquals(listOf("Mlijeko" to 2), list.itemsToBuy.map { it.name to it.quantity })
    }

    @Test
    fun `bought item moves to the bought items`() = runPresenterTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)

        presenter.toggleItem(list.itemsToBuy.first())

        assertEquals(listOf("Kruh"), list.itemsToBuy.names())
        assertEquals(listOf("Mlijeko"), list.boughtItems.names())
    }

    @Test
    fun `second toggle returns the item to its old place`() = runPresenterTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)
        presenter.toggleItem(list.itemsToBuy.first())

        presenter.toggleItem(list.boughtItems.single())

        assertEquals(listOf("Mlijeko", "Kruh"), list.itemsToBuy.names())
        assertEquals(emptyList<String>(), list.boughtItems.names())
    }

    @Test
    fun `deleting bought items keeps the rest`() = runPresenterTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)
        repository.addItem(listId, "Kruh", quantity = 1)
        presenter.toggleItem(list.itemsToBuy.first())

        presenter.deleteBoughtItems()

        assertEquals(listOf("Kruh"), list.itemsToBuy.names())
        assertEquals(emptyList<String>(), list.boughtItems.names())
    }

    @Test
    fun `list is deleted only after it is confirmed`() = runPresenterTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)

        presenter.askToDeleteList()
        assertEquals(true, view.isConfirmingDelete)
        assertEquals(0, view.closes)

        presenter.deleteList()
        assertEquals(false, view.isConfirmingDelete)
        assertEquals(1, view.closes)
    }

    @Test
    fun `cancelled delete keeps the list`() = runPresenterTest {
        presenter.askToDeleteList()
        presenter.cancelDeleteList()

        assertEquals(false, view.isConfirmingDelete)
        assertEquals(0, view.closes)
    }

    @Test
    fun `back closes the screen`() = runPresenterTest {
        presenter.goBack()

        assertEquals(1, view.closes)
    }

    @Test
    fun `new view after a rotation shows the same state`() = runPresenterTest {
        repository.addItem(listId, "Mlijeko", quantity = 1)
        presenter.changeNewItemName("Kru")
        presenter.askToDeleteList()
        presenter.detach()

        val newView = FakeListDetailView()
        presenter.attach(newView)

        assertEquals(view.list, newView.list)
        assertEquals("Kru", newView.newItem?.name)
        assertEquals(true, newView.isConfirmingDelete)
    }

    @Test
    fun `nothing is shown after the presenter is destroyed`() = runPresenterTest {
        presenter.destroy()
        repository.addItem(listId, "Mlijeko", quantity = 1)

        assertEquals(emptyList<String>(), list.itemsToBuy.names())
    }

    private fun List<ShoppingItem>.names(): List<String> = map { it.name }

    private fun runPresenterTest(body: suspend TestScope.() -> Unit) = runTest {
        listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        presenter.attach(view)
        body()
    }
}
