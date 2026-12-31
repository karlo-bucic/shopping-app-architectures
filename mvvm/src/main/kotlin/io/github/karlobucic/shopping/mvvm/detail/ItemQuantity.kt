package io.github.karlobucic.shopping.mvvm.detail

import io.github.karlobucic.shopping.core.data.model.ItemUnit

/** How much one click on plus or minus changes the quantity. It is also the quantity an empty field stands for. */
internal val ItemUnit.step: Int
    get() = when (this) {
        ItemUnit.GRAM, ItemUnit.MILLILITER -> 100
        ItemUnit.DECAGRAM -> 10
        ItemUnit.PIECE, ItemUnit.KILOGRAM, ItemUnit.DECILITER, ItemUnit.LITER, ItemUnit.PACK -> 1
    }

internal data class ItemQuantity(val amount: Int, val unit: ItemUnit) {

    /** Next round quantity, so 250 g goes to 300 g. */
    fun increased() = copy(amount = (amount / unit.step + 1) * unit.step)

    /** Previous round quantity, or the same one when there is nothing left to take away. */
    fun decreased() = copy(amount = ((amount - 1) / unit.step * unit.step).takeIf { it > 0 } ?: amount)

    /** Sum in the smaller of the two units, so that nothing has to be rounded. Both must be of the same kind. */
    operator fun plus(other: ItemQuantity): ItemQuantity {
        require(unit.kind == other.unit.kind) { "Cannot add ${other.unit} to $unit" }
        val smaller = minOf(unit, other.unit, compareBy { it.size })
        return ItemQuantity((amount * unit.size + other.amount * other.unit.size) / smaller.size, smaller)
    }
}
