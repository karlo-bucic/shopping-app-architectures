package io.github.karlobucic.shopping.mvp.detail

import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import io.github.karlobucic.shopping.mvp.base.BasePresenter
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ListDetailPresenter(
    private val listId: Long,
    private val repository: ShoppingRepository,
) : BasePresenter<ListDetailContract.View>(), ListDetailContract.Presenter {

    /** Null until the list is loaded. */
    private var list: ListDetail? = null

    private var newItem = NewItemInput()
        set(value) {
            field = value
            view?.showNewItem(value)
        }

    private var isConfirmingDelete = false
        set(value) {
            field = value
            if (value) view?.showDeleteDialog() else view?.hideDeleteDialog()
        }

    override fun showState(view: ListDetailContract.View) {
        list?.let(view::showList)
        view.showNewItem(newItem)
        if (isConfirmingDelete) view.showDeleteDialog()
    }

    override suspend fun observeData() {
        combine(repository.observeListSummary(listId), repository.observeItems(listId), ::createDetail)
            // A deleted list loses its items a moment later, but the screen should close only once.
            .distinctUntilChanged()
            .collect { detail ->
                list = detail
                if (detail == null) view?.close() else view?.showList(detail)
            }
    }

    override fun goBack() {
        view?.close()
    }

    override fun toggleItem(item: ShoppingItem) {
        scope.launch { repository.updateItem(item.copy(isBought = !item.isBought)) }
    }

    override fun deleteBoughtItems() {
        scope.launch { repository.deleteBoughtItems(listId) }
    }

    override fun changeNewItemName(name: String) {
        newItem = newItem.copy(name = name, isNameError = false)
    }

    override fun changeNewItemQuantity(quantity: Int?) {
        newItem = newItem.copy(quantity = quantity?.takeIf { it > 0 })
    }

    override fun increaseNewItemQuantity() {
        newItem = newItem.copy(quantity = newItem.itemQuantity().increased().amount)
    }

    override fun decreaseNewItemQuantity() {
        newItem = newItem.copy(quantity = newItem.itemQuantity().decreased().amount)
    }

    override fun changeNewItemUnit(unit: ItemUnit) {
        if (newItem.unit != unit) newItem = newItem.copy(unit = unit, quantity = unit.step)
    }

    override fun addNewItem() {
        val input = newItem
        if (input.name.isBlank()) {
            newItem = input.copy(isNameError = true)
            return
        }
        newItem = NewItemInput()
        val added = input.itemQuantity()
        scope.launch {
            val existing = repository.observeItems(listId).first().find {
                it.name.isSameNameAs(input.name) && it.unit.kind == added.unit.kind
            }
            if (existing == null) {
                repository.addItem(listId, input.name.trim(), added.amount, added.unit)
            } else {
                val total = ItemQuantity(existing.quantity, existing.unit) + added
                repository.updateItem(existing.copy(quantity = total.amount, unit = total.unit, isBought = false))
            }
        }
    }

    override fun askToDeleteList() {
        isConfirmingDelete = true
    }

    override fun cancelDeleteList() {
        isConfirmingDelete = false
    }

    override fun deleteList() {
        isConfirmingDelete = false
        scope.launch { repository.deleteList(listId) }
    }

    /** Returns null when the list no longer exists. */
    private fun createDetail(summary: ShoppingListSummary?, items: List<ShoppingItem>): ListDetail? {
        if (summary == null) return null
        val (boughtItems, itemsToBuy) = items.partition { it.isBought }
        return ListDetail(summary.list.name, summary.group, itemsToBuy, boughtItems)
    }

    private fun NewItemInput.itemQuantity() = ItemQuantity(quantity ?: defaultQuantity, unit)

    private fun String.isSameNameAs(other: String): Boolean =
        withoutSpaces().equals(other.withoutSpaces(), ignoreCase = true)

    private fun String.withoutSpaces(): String = filterNot { it.isWhitespace() }
}
