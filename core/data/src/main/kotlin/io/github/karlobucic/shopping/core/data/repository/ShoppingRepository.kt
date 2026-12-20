package io.github.karlobucic.shopping.core.data.repository

import android.content.Context
import androidx.room.Room
import io.github.karlobucic.shopping.core.data.local.ShoppingDatabase
import io.github.karlobucic.shopping.core.data.model.Group
import io.github.karlobucic.shopping.core.data.model.ShoppingItem
import io.github.karlobucic.shopping.core.data.model.ShoppingListSummary
import kotlinx.coroutines.flow.Flow

/**
 * Stores groups, shopping lists and items exactly as it is told to.
 *
 * Validation and business rules (merging duplicate items, the default
 * group, when a list is complete) are deliberately left to the callers,
 * because that is the code the architectures are compared on.
 */
interface ShoppingRepository {

    fun observeGroups(): Flow<List<Group>>

    fun observeListSummaries(): Flow<List<ShoppingListSummary>>

    fun observeListSummary(listId: Long): Flow<ShoppingListSummary?>

    fun observeItems(listId: Long): Flow<List<ShoppingItem>>

    suspend fun addGroup(name: String): Long

    suspend fun addList(name: String, groupId: Long): Long

    suspend fun deleteList(listId: Long)

    suspend fun addItem(listId: Long, name: String, quantity: Int): Long

    suspend fun updateItem(item: ShoppingItem)

    suspend fun deleteBoughtItems(listId: Long)

    companion object {
        /** Creates the Room backed repository. Call it once per process, for example in `Application`. */
        fun create(context: Context): ShoppingRepository {
            val database = Room.databaseBuilder(
                context.applicationContext,
                ShoppingDatabase::class.java,
                "shopping.db",
            ).build()
            return RoomShoppingRepository(database)
        }
    }
}
