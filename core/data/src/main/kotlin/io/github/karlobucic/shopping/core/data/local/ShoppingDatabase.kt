package io.github.karlobucic.shopping.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [GroupEntity::class, ShoppingListEntity::class, ShoppingItemEntity::class],
    version = 1,
)
internal abstract class ShoppingDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun shoppingListDao(): ShoppingListDao
    abstract fun shoppingItemDao(): ShoppingItemDao
}
