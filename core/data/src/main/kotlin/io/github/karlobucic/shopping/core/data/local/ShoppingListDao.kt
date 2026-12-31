package io.github.karlobucic.shopping.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

private const val SELECT_SUMMARY = """
    SELECT l.id, l.name, l.createdAt, l.groupId, g.name AS groupName, g.colorIndex AS groupColorIndex,
           COUNT(i.id) AS itemCount,
           COALESCE(SUM(i.isBought), 0) AS boughtCount
    FROM shopping_list AS l
    INNER JOIN shopping_group AS g ON g.id = l.groupId
    LEFT JOIN shopping_item AS i ON i.listId = l.id
"""

@Dao
internal interface ShoppingListDao {

    @Query("$SELECT_SUMMARY GROUP BY l.id ORDER BY g.name COLLATE NOCASE, l.createdAt")
    fun observeSummaries(): Flow<List<ShoppingListSummaryRow>>

    @Query("$SELECT_SUMMARY WHERE l.id = :listId GROUP BY l.id")
    fun observeSummary(listId: Long): Flow<ShoppingListSummaryRow?>

    @Insert
    suspend fun insert(list: ShoppingListEntity): Long

    @Query("DELETE FROM shopping_list WHERE id = :listId")
    suspend fun delete(listId: Long)
}
