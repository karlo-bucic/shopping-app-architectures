package io.github.karlobucic.shopping.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ShoppingItemDao {

    @Query("SELECT * FROM shopping_item WHERE listId = :listId ORDER BY id")
    fun observeByList(listId: Long): Flow<List<ShoppingItemEntity>>

    @Insert
    suspend fun insert(item: ShoppingItemEntity): Long

    @Update
    suspend fun update(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_item WHERE listId = :listId AND isBought = 1")
    suspend fun deleteBought(listId: Long)
}
