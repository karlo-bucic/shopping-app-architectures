package io.github.karlobucic.shopping.mvp.detail

/** Remembers what the presenter has shown last. */
class FakeListDetailView : ListDetailContract.View {

    var list: ListDetail? = null
    var newItem: NewItemInput? = null
    var isConfirmingDelete = false
    var closes = 0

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

    override fun close() {
        closes++
    }
}
