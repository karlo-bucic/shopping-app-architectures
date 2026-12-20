package io.github.karlobucic.shopping.mvvm.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class ListsViewModel(
    private val repository: ShoppingRepository,
) : ViewModel() {

    private val selectedGroupId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<ListsUiState> =
        combine(repository.observeListSummaries(), selectedGroupId, ::createUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListsUiState())

    private val _newList = MutableStateFlow<NewListUiState?>(null)

    /** The form for a new list, or null while it is closed. */
    val newList: StateFlow<NewListUiState?> = _newList.asStateFlow()

    /** Shows only the lists of one group, or all lists when [groupId] is null. */
    fun selectGroup(groupId: Long?) {
        selectedGroupId.value = groupId
    }

    fun openNewList() {
        _newList.value = NewListUiState()
    }

    fun closeNewList() {
        _newList.value = null
    }

    fun changeNewListName(name: String) {
        _newList.update { it?.copy(name = name, isNameError = false) }
    }

    /** Selects a group for the new list. Clicking the selected group again clears the choice. */
    fun toggleNewListGroup(groupId: Long) {
        _newList.update { form ->
            form?.copy(selectedGroupId = groupId.takeIf { it != form.selectedGroupId }, isNewGroup = false)
        }
    }

    fun toggleNewGroup() {
        _newList.update { it?.copy(selectedGroupId = null, isNewGroup = !it.isNewGroup) }
    }

    fun changeNewGroupName(name: String) {
        _newList.update { it?.copy(newGroupName = name, isNewGroupNameError = false) }
    }

    fun saveNewList() {
        val form = _newList.value ?: return
        val isNameError = form.name.isBlank()
        val isNewGroupNameError = form.isNewGroup && form.newGroupName.isBlank()
        if (isNameError || isNewGroupNameError) {
            _newList.value = form.copy(isNameError = isNameError, isNewGroupNameError = isNewGroupNameError)
            return
        }
        closeNewList()
        viewModelScope.launch {
            val groupId = when {
                form.isNewGroup -> findOrAddGroup(form.newGroupName.trim())
                else -> form.selectedGroupId ?: findOrAddGroup(DEFAULT_GROUP_NAME)
            }
            repository.addList(form.name.trim(), groupId)
            // Otherwise the filter would hide the list that was just added.
            if (selectedGroupId.value != groupId) selectedGroupId.value = null
        }
    }

    private suspend fun findOrAddGroup(name: String): Long =
        repository.observeGroups().first().find { it.name.equals(name, ignoreCase = true) }?.id
            ?: repository.addGroup(name)

    private fun createUiState(summaries: List<ShoppingListSummary>, selectedGroupId: Long?): ListsUiState {
        val groups = summaries.map { it.group }.distinct()
        val visibleGroups = groups.filter { it.id == selectedGroupId }.ifEmpty { groups }
        return ListsUiState(
            groups = groups,
            selectedGroupId = selectedGroupId.takeIf { id -> groups.any { it.id == id } },
            sections = visibleGroups.map { group ->
                GroupSection(group, summaries.filter { it.group == group }.map { it.toListItem() })
            },
            isEmpty = summaries.isEmpty(),
        )
    }

    private fun ShoppingListSummary.toListItem() = ListItem(
        id = list.id,
        name = list.name,
        boughtCount = boughtCount,
        itemCount = itemCount,
        isCompleted = itemCount > 0 && boughtCount == itemCount,
    )

    private companion object {
        const val DEFAULT_GROUP_NAME = "Ostalo"
    }
}
