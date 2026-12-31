package io.github.karlobucic.shopping.mvp.lists

import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import io.github.karlobucic.shopping.core.data.repository.ShoppingRepository
import io.github.karlobucic.shopping.mvp.base.BasePresenter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ListsPresenter(
    private val repository: ShoppingRepository,
) : BasePresenter<ListsContract.View>(), ListsContract.Presenter {

    /** Null until the lists are loaded. */
    private var summaries: List<ShoppingListSummary>? = null

    private var selectedGroupId: Long? = null

    /** The form for a new list, or null while it is closed. */
    private var newList: NewListInput? = null
        set(value) {
            field = value
            if (value == null) view?.hideNewList() else view?.showNewList(value)
        }

    /** The list or group the user is asked about, or null when there is nothing to confirm. */
    private var deleteRequest: DeleteRequest? = null
        set(value) {
            field = value
            if (value == null) view?.hideDeleteDialog() else view?.showDeleteDialog(value)
        }

    override fun showState(view: ListsContract.View) {
        showLists()
        newList?.let(view::showNewList)
        deleteRequest?.let(view::showDeleteDialog)
    }

    override suspend fun observeData() {
        repository.observeListSummaries().collect {
            summaries = it
            showLists()
        }
    }

    override fun selectGroup(groupId: Long?) {
        selectedGroupId = groupId
        showLists()
    }

    override fun clickList(listId: Long) {
        view?.openList(listId)
    }

    override fun openNewList() {
        newList = NewListInput()
        scope.launch {
            val colorIndex = firstFreeColor()
            newList = newList?.copy(newGroupColorIndex = colorIndex)
        }
    }

    override fun closeNewList() {
        newList = null
    }

    override fun changeNewListName(name: String) {
        newList = newList?.copy(name = name, isNameError = false)
    }

    override fun toggleNewListGroup(groupId: Long) {
        newList = newList?.let { input ->
            input.copy(selectedGroupId = groupId.takeIf { it != input.selectedGroupId }, isNewGroup = false)
        }
    }

    override fun toggleNewGroup() {
        newList = newList?.let { it.copy(selectedGroupId = null, isNewGroup = !it.isNewGroup) }
    }

    override fun changeNewGroupName(name: String) {
        newList = newList?.copy(newGroupName = name, isNewGroupNameError = false)
    }

    override fun changeNewGroupColor(colorIndex: Int) {
        newList = newList?.copy(newGroupColorIndex = colorIndex)
    }

    override fun saveNewList() {
        val input = newList ?: return
        val isNameError = input.name.isBlank()
        val isNewGroupNameError = input.isNewGroup && input.newGroupName.isBlank()
        if (isNameError || isNewGroupNameError) {
            newList = input.copy(isNameError = isNameError, isNewGroupNameError = isNewGroupNameError)
            return
        }
        closeNewList()
        scope.launch {
            val groupId = when {
                input.isNewGroup -> findOrAddGroup(input.newGroupName.trim(), input.newGroupColorIndex)
                else -> input.selectedGroupId ?: findOrAddGroup(DEFAULT_GROUP_NAME, firstFreeColor())
            }
            repository.addList(input.name.trim(), groupId)
            // Otherwise the filter would hide the list that was just added.
            if (selectedGroupId != groupId) selectGroup(null)
        }
    }

    override fun askToDeleteList(list: ListItem) {
        deleteRequest = DeleteRequest.OfList(list.id, list.name)
    }

    override fun askToDeleteGroup(group: Group) {
        scope.launch {
            val listCount = repository.observeListSummaries().first().count { it.group.id == group.id }
            deleteRequest = DeleteRequest.OfGroup(group.id, group.name, listCount)
        }
    }

    override fun cancelDelete() {
        deleteRequest = null
    }

    override fun confirmDelete() {
        val request = deleteRequest ?: return
        deleteRequest = null
        scope.launch {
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

    private fun showLists() {
        val summaries = summaries ?: return
        if (summaries.isEmpty()) view?.showNoLists() else view?.showLists(createContent(summaries))
    }

    private fun createContent(summaries: List<ShoppingListSummary>): ListsContent {
        val groups = summaries.map { it.group }.distinct()
        val visibleGroups = groups.filter { it.id == selectedGroupId }.ifEmpty { groups }
        return ListsContent(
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

    private companion object {
        const val DEFAULT_GROUP_NAME = "Ostalo"
    }
}
