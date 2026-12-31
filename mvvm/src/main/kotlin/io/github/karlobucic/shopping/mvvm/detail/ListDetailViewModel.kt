package io.github.karlobucic.shopping.mvvm.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ListDetailViewModel(
    private val listId: Long,
    private val repository: ShoppingRepository,
) : ViewModel() {

    val uiState: StateFlow<ListDetailUiState> =
        combine(repository.observeListSummary(listId), repository.observeItems(listId), ::createUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListDetailUiState())

    private val _newItem = MutableStateFlow(NewItemUiState())
    val newItem: StateFlow<NewItemUiState> = _newItem.asStateFlow()

    private val _isConfirmingDelete = MutableStateFlow(false)

    /** Whether the user is being asked to confirm deleting the list. */
    val isConfirmingDelete: StateFlow<Boolean> = _isConfirmingDelete.asStateFlow()

    fun toggleItem(item: ShoppingItem) {
        viewModelScope.launch { repository.updateItem(item.copy(isBought = !item.isBought)) }
    }

    fun changeNewItemName(name: String) {
        _newItem.update { it.copy(name = name, isNameError = false) }
    }

    /** Takes the typed quantity, or null when the field is empty. Zero counts as empty. */
    fun changeNewItemQuantity(quantity: Int?) {
        _newItem.update { form -> form.copy(quantity = quantity?.takeIf { it > 0 }) }
    }

    fun increaseNewItemQuantity() {
        _newItem.update { it.copy(quantity = it.itemQuantity().increased().amount) }
    }

    fun decreaseNewItemQuantity() {
        _newItem.update { it.copy(quantity = it.itemQuantity().decreased().amount) }
    }

    /** Selects a unit and starts from its usual quantity, because 2 pieces say nothing about grams. */
    fun changeNewItemUnit(unit: ItemUnit) {
        _newItem.update { if (it.unit == unit) it else it.copy(unit = unit, quantity = unit.step) }
    }

    /**
     * Adds the new item. If the list already has it, the quantities are summed and it has to be bought again.
     * Quantities that cannot be summed, like pieces and grams, stay separate items.
     */
    fun addNewItem() {
        val form = _newItem.value
        if (form.name.isBlank()) {
            _newItem.value = form.copy(isNameError = true)
            return
        }
        _newItem.value = NewItemUiState()
        val added = form.itemQuantity()
        viewModelScope.launch {
            val existing = repository.observeItems(listId).first().find {
                it.name.isSameNameAs(form.name) && it.unit.kind == added.unit.kind
            }
            if (existing == null) {
                repository.addItem(listId, form.name.trim(), added.amount, added.unit)
            } else {
                val total = ItemQuantity(existing.quantity, existing.unit) + added
                repository.updateItem(existing.copy(quantity = total.amount, unit = total.unit, isBought = false))
            }
        }
    }

    fun deleteBoughtItems() {
        viewModelScope.launch { repository.deleteBoughtItems(listId) }
    }

    fun askToDeleteList() {
        _isConfirmingDelete.value = true
    }

    fun cancelDeleteList() {
        _isConfirmingDelete.value = false
    }

    fun deleteList() {
        _isConfirmingDelete.value = false
        viewModelScope.launch { repository.deleteList(listId) }
    }

    private fun createUiState(summary: ShoppingListSummary?, items: List<ShoppingItem>): ListDetailUiState {
        val (boughtItems, itemsToBuy) = items.partition { it.isBought }
        return ListDetailUiState(
            name = summary?.list?.name.orEmpty(),
            group = summary?.group,
            itemsToBuy = itemsToBuy,
            boughtItems = boughtItems,
            isDeleted = summary == null,
        )
    }

    private fun NewItemUiState.itemQuantity() = ItemQuantity(quantity ?: defaultQuantity, unit)

    private fun String.isSameNameAs(other: String): Boolean =
        withoutSpaces().equals(other.withoutSpaces(), ignoreCase = true)

    private fun String.withoutSpaces(): String = filterNot { it.isWhitespace() }
}
