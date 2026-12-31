package io.github.karlobucic.shopping.mvp.lists

import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.mvp.base.Presenter as BasePresenter

/** Everything the lists screen and its presenter can ask of each other. */
interface ListsContract {

    interface View {
        fun showLists(content: ListsContent)
        fun showNoLists()

        fun showNewList(input: NewListInput)
        fun hideNewList()

        fun showDeleteDialog(request: DeleteRequest)
        fun hideDeleteDialog()

        fun openList(listId: Long)
    }

    interface Presenter : BasePresenter<View> {
        /** Shows only the lists of one group, or all lists when [groupId] is null. */
        fun selectGroup(groupId: Long?)
        fun clickList(listId: Long)

        fun openNewList()
        fun closeNewList()
        fun changeNewListName(name: String)

        /** Selects a group for the new list. Clicking the selected group again clears the choice. */
        fun toggleNewListGroup(groupId: Long)
        fun toggleNewGroup()
        fun changeNewGroupName(name: String)
        fun changeNewGroupColor(colorIndex: Int)
        fun saveNewList()

        fun askToDeleteList(list: ListItem)
        fun askToDeleteGroup(group: Group)
        fun cancelDelete()
        fun confirmDelete()
    }
}
