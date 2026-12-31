package io.github.karlobucic.shopping.mvp.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The view the presenter talks to. It only remembers what to show, and [ListDetailScreen] draws it. */
internal class ListDetailViewState(
    private val onClose: () -> Unit,
) : ListDetailContract.View {

    /** Null until the list is loaded. */
    var list by mutableStateOf<ListDetail?>(null)
        private set
    var newItem by mutableStateOf(NewItemInput())
        private set
    var isConfirmingDelete by mutableStateOf(false)
        private set

    override fun showList(list: ListDetail) {
        this.list = list
    }

    override fun showNewItem(input: NewItemInput) {
        newItem = input
    }

    override fun showDeleteDialog() {
        isConfirmingDelete = true
    }

    override fun hideDeleteDialog() {
        isConfirmingDelete = false
    }

    override fun close() = onClose()
}
