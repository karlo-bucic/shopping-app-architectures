package io.github.karlobucic.shopping.mvp.detail

import io.github.karlobucic.shopping.core.data.model.ItemUnit
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.mvp.base.Presenter as BasePresenter

/** Everything the list detail screen and its presenter can ask of each other. */
interface ListDetailContract {

    interface View {
        fun showList(list: ListDetail)
        fun showNewItem(input: NewItemInput)

        fun showDeleteDialog()
        fun hideDeleteDialog()

        fun close()
    }

    interface Presenter : BasePresenter<View> {
        fun goBack()
        fun toggleItem(item: ShoppingItem)
        fun deleteBoughtItems()

        fun changeNewItemName(name: String)

        /** Takes the typed quantity, or null when the field is empty. Zero counts as empty. */
        fun changeNewItemQuantity(quantity: Int?)
        fun increaseNewItemQuantity()
        fun decreaseNewItemQuantity()

        /** Selects a unit and starts from its usual quantity, because 2 pieces say nothing about grams. */
        fun changeNewItemUnit(unit: ItemUnit)

        /**
         * Adds the new item. If the list already has it, the quantities are summed and it has to be bought again.
         * Quantities that cannot be summed, like pieces and grams, stay separate items.
         */
        fun addNewItem()

        fun askToDeleteList()
        fun cancelDeleteList()
        fun deleteList()
    }
}
