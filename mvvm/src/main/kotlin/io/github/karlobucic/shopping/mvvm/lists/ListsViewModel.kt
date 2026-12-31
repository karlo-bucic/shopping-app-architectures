package io.github.karlobucic.shopping.mvvm.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.karlobucic.shopping.core.data.model.Group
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

    private val _deleteRequest = MutableStateFlow<DeleteRequest?>(null)

    /** The list or group the user is asked about, or null when there is nothing to confirm. */
    val deleteRequest: StateFlow<DeleteRequest?> = _deleteRequest.asStateFlow()

    /** Shows only the lists of one group, or all lists when [groupId] is null. */
    fun selectGroup(groupId: Long?) {
        selectedGroupId.value = groupId
    }

    fun openNewList() {
        _newList.value = NewListUiState()
        viewModelScope.launch {
            val colorIndex = firstFreeColor()
            _newList.update { it?.copy(newGroupColorIndex = colorIndex) }
        }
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

    fun changeNewGroupColor(colorIndex: Int) {
        _newList.update { it?.copy(newGroupColorIndex = colorIndex) }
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
                form.isNewGroup -> findOrAddGroup(form.newGroupName.trim(), form.newGroupColorIndex)
                else -> form.selectedGroupId ?: findOrAddGroup(DEFAULT_GROUP_NAME, firstFreeColor())
            }
            repository.addList(form.name.trim(), groupId)
            // Otherwise the filter would hide the list that was just added.
            if (selectedGroupId.value != groupId) selectedGroupId.value = null
        }
    }

    fun askToDeleteList(list: ListItem) {
        _deleteRequest.value = DeleteRequest.OfList(list.id, list.name)
    }

    fun askToDeleteGroup(group: Group) {
        viewModelScope.launch {
            val listCount = repository.observeListSummaries().first().count { it.group.id == group.id }
            _deleteRequest.value = DeleteRequest.OfGroup(group.id, group.name, listCount)
        }
    }

    fun cancelDelete() {
        _deleteRequest.value = null
    }

    fun confirmDelete() {
        val request = _deleteRequest.value ?: return
        _deleteRequest.value = null
        viewModelScope.launch {
            when (request) {
                is DeleteRequest.OfList -> repository.deleteList(request.id)
                is DeleteRequest.OfGroup -> repository.deleteGroup(request.id)
            }
        }
    }

    /** A group that is already on the screen keeps its colour, because the user did not ask to change it. */
    private suspend fun findOrAddGroup(name: String, colorIndex: Int): Long {
        val existing = repository.observeGroups().first().find { it.name.equals(name, ignoreCase = true) }
            ?: return repository.addGroup(name, colorIndex)
        if (existing !in shownGroups()) repository.updateGroup(existing.copy(colorIndex = colorIndex))
        return existing.id
    }

    private suspend fun firstFreeColor(): Int {
        val usedColors = shownGroups().map { it.colorIndex }
        return generateSequence(0) { it + 1 }.first { it !in usedColors }
    }

    private suspend fun shownGroups(): List<Group> = repository.observeListSummaries().first().map { it.group }.distinct()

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
