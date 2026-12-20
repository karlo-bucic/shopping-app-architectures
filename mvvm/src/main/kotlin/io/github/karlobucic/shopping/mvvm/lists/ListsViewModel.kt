package io.github.karlobucic.shopping.mvvm.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ListsViewModel(
    private val repository: ShoppingRepository,
) : ViewModel() {

    private val selectedGroupId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<ListsUiState> =
        combine(repository.observeListSummaries(), selectedGroupId, ::createUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListsUiState())

    /** Shows only the lists of one group, or all lists when [groupId] is null. */
    fun selectGroup(groupId: Long?) {
        selectedGroupId.value = groupId
    }

    private fun createUiState(summaries: List<ShoppingListSummary>, selectedGroupId: Long?): ListsUiState {
        val groups = summaries.map { it.group }.distinct()
        val visibleGroups = groups.filter { it.id == selectedGroupId }.ifEmpty { groups }
        return ListsUiState(
            groups = groups,
            selectedGroupId = selectedGroupId.takeIf { id -> groups.any { it.id == id } },
            sections = visibleGroups.map { group ->
                GroupSection(group, summaries.filter { it.group == group }.map { it.toListItem() })
            },
        )
    }

    private fun ShoppingListSummary.toListItem() = ListItem(
        id = list.id,
        name = list.name,
        boughtCount = boughtCount,
        itemCount = itemCount,
        isCompleted = itemCount > 0 && boughtCount == itemCount,
    )
}
