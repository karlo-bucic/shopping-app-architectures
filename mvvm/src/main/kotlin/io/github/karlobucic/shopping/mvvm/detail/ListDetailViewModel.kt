package io.github.karlobucic.shopping.mvvm.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListDetailViewModel(
    private val listId: Long,
    private val repository: ShoppingRepository,
) : ViewModel() {

    val uiState: StateFlow<ListDetailUiState> =
        combine(repository.observeListSummary(listId), repository.observeItems(listId), ::createUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListDetailUiState())

    fun toggleItem(item: ShoppingItem) {
        viewModelScope.launch { repository.updateItem(item.copy(isBought = !item.isBought)) }
    }

    private fun createUiState(summary: ShoppingListSummary?, items: List<ShoppingItem>): ListDetailUiState {
        val (boughtItems, itemsToBuy) = items.partition { it.isBought }
        return ListDetailUiState(
            name = summary?.list?.name.orEmpty(),
            group = summary?.group,
            itemsToBuy = itemsToBuy,
            boughtItems = boughtItems,
        )
    }
}
