package io.github.karlobucic.shopping.mvp.lists

/** Remembers what the presenter has shown last. */
class FakeListsView : ListsContract.View {

    var content: ListsContent? = null
    var isEmpty = false
    var newList: NewListInput? = null
    var deleteRequest: DeleteRequest? = null
    val openedLists = mutableListOf<Long>()

    override fun showLists(content: ListsContent) {
        this.content = content
        isEmpty = false
    }

    override fun showNoLists() {
        content = null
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

    override fun openList(listId: Long) {
        openedLists += listId
    }
}
