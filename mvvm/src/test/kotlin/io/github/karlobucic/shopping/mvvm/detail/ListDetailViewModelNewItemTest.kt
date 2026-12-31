package io.github.karlobucic.shopping.mvvm.detail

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

class ListDetailViewModelNewItemTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeShoppingRepository()
    private var listId = 0L

    // Lazy, so that it is created after the rule has replaced the main dispatcher.
    private val viewModel by lazy { ListDetailViewModel(listId, repository) }

    @Test
    fun `new item is added and the field is cleared`() = runViewModelTest {
        addItem("  Mlijeko ", quantity = 2)

        assertEquals(listOf("Mlijeko" to 2), savedItems().map { it.name to it.quantity })
        assertEquals(NewItemUiState(), viewModel.newItem.value)
    }

    @Test
    fun `existing item gets the sum of quantities`() = runViewModelTest {
        addItem("Mlijeko", quantity = 2)
        addItem("mlijeko", quantity = 3)

        assertEquals(listOf("Mlijeko" to 5), savedItems().map { it.name to it.quantity })
    }

    @Test
    fun `letter case and spaces do not make a new item`() = runViewModelTest {
        addItem("Maslinovo ulje", quantity = 1)
        addItem(" MASLINOVO  ulje ", quantity = 1)
        addItem("maslinovoulje", quantity = 1)

        assertEquals(listOf("Maslinovo ulje" to 3), savedItems().map { it.name to it.quantity })
    }

    @Test
    fun `bought item has to be bought again when more is added`() = runViewModelTest {
        addItem("Mlijeko", quantity = 1)
        viewModel.toggleItem(savedItems().single())

        addItem("Mlijeko", quantity = 1)

        val item = savedItems().single()
        assertEquals(2, item.quantity)
        assertEquals(false, item.isBought)
    }

    @Test
    fun `same item on another list is left alone`() = runViewModelTest {
        val otherListId = repository.addList("Roštilj", groupId = 1)
        repository.addItem(otherListId, "Kruh", quantity = 4)

        addItem("Kruh", quantity = 1)

        assertEquals(listOf(1), savedItems().map { it.quantity })
        assertEquals(listOf(4), repository.observeItems(otherListId).first().map { it.quantity })
    }

    @Test
    fun `blank name is an error until it is changed`() = runViewModelTest {
        addItem("   ", quantity = 2)

        assertEquals(NewItemUiState(name = "   ", quantity = 2, isNameError = true), viewModel.newItem.value)
        assertEquals(emptyList<ShoppingItem>(), savedItems())

        viewModel.changeNewItemName("M")

        assertEquals(false, viewModel.newItem.value.isNameError)
    }

    @Test
    fun `stepper moves by one and stops at one`() = runViewModelTest {
        viewModel.increaseNewItemQuantity()
        assertEquals(2, viewModel.newItem.value.quantity)

        repeat(3) { viewModel.decreaseNewItemQuantity() }
        assertEquals(1, viewModel.newItem.value.quantity)
    }

    @Test
    fun `stepper moves grams to the next round quantity`() = runViewModelTest {
        viewModel.changeNewItemUnit(ItemUnit.GRAM)
        assertEquals(100, viewModel.newItem.value.quantity)

        viewModel.changeNewItemQuantity(250)
        viewModel.increaseNewItemQuantity()
        assertEquals(300, viewModel.newItem.value.quantity)

        viewModel.changeNewItemQuantity(250)
        viewModel.decreaseNewItemQuantity()
        assertEquals(200, viewModel.newItem.value.quantity)
    }

    @Test
    fun `small quantity stays when there is nothing to take away`() = runViewModelTest {
        viewModel.changeNewItemUnit(ItemUnit.GRAM)
        viewModel.changeNewItemQuantity(50)

        viewModel.decreaseNewItemQuantity()

        assertEquals(50, viewModel.newItem.value.quantity)
    }

    @Test
    fun `empty and zero quantity fall back to the default`() = runViewModelTest {
        addItem("Šunka", quantity = null, unit = ItemUnit.GRAM)
        addItem("Kruh", quantity = 0)

        assertEquals(listOf("Šunka" to 100, "Kruh" to 1), savedItems().map { it.name to it.quantity })
    }

    @Test
    fun `clicking the selected unit keeps the quantity`() = runViewModelTest {
        viewModel.changeNewItemQuantity(6)
        viewModel.changeNewItemUnit(ItemUnit.PIECE)

        assertEquals(6, viewModel.newItem.value.quantity)
    }

    @Test
    fun `different units of weight are summed in the smaller one`() = runViewModelTest {
        addItem("Meso", quantity = 1, unit = ItemUnit.KILOGRAM)
        addItem("meso", quantity = 500, unit = ItemUnit.GRAM)
        assertEquals(listOf(1_500 to ItemUnit.GRAM), savedItems().map { it.quantity to it.unit })

        addItem("Meso", quantity = 2, unit = ItemUnit.KILOGRAM)
        assertEquals(listOf(3_500 to ItemUnit.GRAM), savedItems().map { it.quantity to it.unit })
    }

    @Test
    fun `pieces and grams of the same item stay apart`() = runViewModelTest {
        addItem("Meso", quantity = 2)
        addItem("Meso", quantity = 500, unit = ItemUnit.GRAM)
        addItem("Meso", quantity = 1)

        assertEquals(
            listOf(3 to ItemUnit.PIECE, 500 to ItemUnit.GRAM),
            savedItems().map { it.quantity to it.unit },
        )
    }

    private fun addItem(name: String, quantity: Int?, unit: ItemUnit = ItemUnit.PIECE) {
        viewModel.changeNewItemName(name)
        viewModel.changeNewItemUnit(unit)
        viewModel.changeNewItemQuantity(quantity)
        viewModel.addNewItem()
    }

    private suspend fun savedItems(): List<ShoppingItem> = repository.observeItems(listId).first()

    private fun runViewModelTest(body: suspend TestScope.() -> Unit) = runTest {
        listId = repository.addList("Tjedna kupovina", repository.addGroup("Hrana"))
        body()
    }
}
