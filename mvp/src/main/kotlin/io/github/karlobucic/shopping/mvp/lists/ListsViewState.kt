package io.github.karlobucic.shopping.mvp.lists

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The view the presenter talks to. It only remembers what to show, and [ListsScreen] draws it. */
internal class ListsViewState(
    private val onOpenList: (Long) -> Unit,
) : ListsContract.View {

    /** Null until the presenter shows something. */
    var content by mutableStateOf<ListsContent?>(null)
        private set
    var isEmpty by mutableStateOf(false)
        private set
    var newList by mutableStateOf<NewListInput?>(null)
        private set
    var deleteRequest by mutableStateOf<DeleteRequest?>(null)
        private set

    override fun showLists(content: ListsContent) {
        this.content = content
        isEmpty = false
    }

    override fun showNoLists() {
        content = ListsContent(groups = emptyList(), selectedGroupId = null, sections = emptyList())
        isEmpty = true
    }

    override fun showNewList(input: NewListInput) {
        newList = input
    }

    override fun hideNewList() {
        newList = null
    }

    override fun showDeleteDialog(request: DeleteRequest) {
        deleteRequest = request
    }

    override fun hideDeleteDialog() {
        deleteRequest = null
    }

    override fun openList(listId: Long) = onOpenList(listId)
}
