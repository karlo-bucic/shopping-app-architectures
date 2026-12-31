package io.github.karlobucic.shopping.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface GroupDao {

    @Query("SELECT * FROM shopping_group ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<GroupEntity>>

    @Insert
    suspend fun insert(group: GroupEntity): Long

    @Update
    suspend fun update(group: GroupEntity)

    /** Lists do not cascade with their group, so that a group cannot take them down by accident. */
    @Transaction
    suspend fun deleteWithLists(groupId: Long) {
        deleteLists(groupId)
        delete(groupId)
    }

    @Query("DELETE FROM shopping_list WHERE groupId = :groupId")
    suspend fun deleteLists(groupId: Long)

    @Query("DELETE FROM shopping_group WHERE id = :groupId")
    suspend fun delete(groupId: Long)
}
