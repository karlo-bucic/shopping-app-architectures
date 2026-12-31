package io.github.karlobucic.shopping.mvvm.lists

/** What the user wants to delete, while they are being asked to confirm it. */
sealed interface DeleteRequest {
    val id: Long
    val name: String

    data class OfList(override val id: Long, override val name: String) : DeleteRequest

    data class OfGroup(override val id: Long, override val name: String, val listCount: Int) : DeleteRequest
}
