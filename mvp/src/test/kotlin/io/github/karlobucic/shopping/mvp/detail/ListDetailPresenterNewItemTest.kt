package io.github.karlobucic.shopping.mvp.detail

import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.testing.FakeShoppingRepository
import io.github.karlobucic.shopping.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ListDetailPresenterNewItemTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val view = FakeListDetailView()
    private val repository = FakeShoppingRepository()
    private var listId = 0L

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val presenter by lazy { ListDetailPresenter(listId, repository) }

    @Test
    fun `new item is added and the field is cleared`() = runPresenterTest {
        addItem("  Mlijeko ", quantity = 2)

        assertEquals(listOf("Mlijeko" to 2), savedItems().map { it.name to it.quantity })
        assertEquals(NewItemInput(), view.newItem)
    }

    @Test
    fun `existing item gets the sum of quantities`() = runPresenterTest {
        addItem("Mlijeko", quantity = 2)
        addItem("mlijeko", quantity = 3)

        assertEquals(listOf("Mlijeko" to 5), savedItems().map { it.name to it.quantity })
    }

    @Test
    fun `letter case and spaces do not make a new item`() = runPresenterTest {
        addItem("Maslinovo ulje", quantity = 1)
        addItem(" MASLINOVO  ulje ", quantity = 1)
        addItem("maslinovoulje", quantity = 1)

        assertEquals(listOf("Maslinovo ulje" to 3), savedItems().map { it.name to it.quantity })
    }

    @Test
    fun `bought item has to be bought again when more is added`() = runPresenterTest {
        addItem("Mlijeko", quantity = 1)
        presenter.toggleItem(savedItems().single())

        addItem("Mlijeko", quantity = 1)

        val item = savedItems().single()
        assertEquals(2, item.quantity)
        assertEquals(false, item.isBought)
    }

    @Test
    fun `same item on another list is left alone`() = runPresenterTest {
        val otherListId = repository.addList("Roštilj", groupId = 1)
        repository.addItem(otherListId, "Kruh", quantity = 4)

        addItem("Kruh", quantity = 1)

        assertEquals(listOf(1), savedItems().map { it.quantity })
        assertEquals(listOf(4), repository.observeItems(otherListId).first().map { it.quantity })
    }

    @Test
    fun `blank name is an error until it is changed`() = runPresenterTest {
        addItem("   ", quantity = 2)

        assertEquals(NewItemInput(name = "   ", quantity = 2, isNameError = true), view.newItem)
        assertEquals(emptyList<ShoppingItem>(), savedItems())

        presenter.changeNewItemName("M")

        assertEquals(false, view.newItem?.isNameError)
    }

    @Test
    fun `stepper moves by one and stops at one`() = runPresenterTest {
        presenter.increaseNewItemQuantity()
        assertEquals(2, view.newItem?.quantity)

        repeat(3) { presenter.decreaseNewItemQuantity() }
        assertEquals(1, view.newItem?.quantity)
    }

    @Test
    fun `stepper moves grams to the next round quantity`() = runPresenterTest {
        presenter.changeNewItemUnit(ItemUnit.GRAM)
        assertEquals(100, view.newItem?.quantity)

        presenter.changeNewItemQuantity(250)
        presenter.increaseNewItemQuantity()
        assertEquals(300, view.newItem?.quantity)

        presenter.changeNewItemQuantity(250)
        presenter.decreaseNewItemQuantity()
        assertEquals(200, view.newItem?.quantity)
    }

    @Test
    fun `small quantity stays when there is nothing to take away`() = runPresenterTest {
        presenter.changeNewItemUnit(ItemUnit.GRAM)
        presenter.changeNewItemQuantity(50)

        presenter.decreaseNewItemQuantity()

        assertEquals(50, view.newItem?.quantity)
    }

    @Test
    fun `empty and zero quantity fall back to the default`() = runPresenterTest {
        addItem("Šunka", quantity = null, unit = ItemUnit.GRAM)
        addItem("Kruh", quantity = 0)

        assertEquals(listOf("Šunka" to 100, "Kruh" to 1), savedItems().map { it.name to it.quantity })
    }

    @Test
    fun `clicking the selected unit keeps the quantity`() = runPresenterTest {
        presenter.changeNewItemQuantity(6)
        presenter.changeNewItemUnit(ItemUnit.PIECE)

        assertEquals(6, view.newItem?.quantity)
    }

    @Test
    fun `different units of weight are summed in the smaller one`() = runPresenterTest {
        addItem("Meso", quantity = 1, unit = ItemUnit.KILOGRAM)
        addItem("meso", quantity = 500, unit = ItemUnit.GRAM)
        assertEquals(listOf(1_500 to ItemUnit.GRAM), savedItems().map { it.quantity to it.unit })

        addItem("Meso", quantity = 2, unit = ItemUnit.KILOGRAM)
        assertEquals(listOf(3_500 to ItemUnit.GRAM), savedItems().map { it.quantity to it.unit })
    }

    @Test
    fun `pieces and grams of the same item stay apart`() = runPresenterTest {
        addItem("Meso", quantity = 2)
        addItem("Meso", quantity = 500, unit = ItemUnit.GRAM)
        addItem("Meso", quantity = 1)

        assertEquals(
            listOf(3 to ItemUnit.PIECE, 500 to ItemUnit.GRAM),
            savedItems().map { it.quantity to it.unit },
        )
    }

    private fun addItem(name: String, quantity: Int?, unit: ItemUnit = ItemUnit.PIECE) {
        presenter.changeNewItemName(name)
        presenter.changeNewItemUnit(unit)
        presenter.changeNewItemQuantity(quantity)
        presenter.addNewItem()
    }

    private suspend fun savedItems(): List<ShoppingItem> = repository.observeItems(listId).first()

    private fun runPresenterTest(body: suspend TestScope.() -> Unit) = runTest {
        listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        presenter.attach(view)
        body()
    }
}
