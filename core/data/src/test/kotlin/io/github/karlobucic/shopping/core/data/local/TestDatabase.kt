package io.github.karlobucic.shopping.core.data.local

import androidx.room.Room
import org.robolectric.RuntimeEnvironment

internal fun inMemoryDatabase(): ShoppingDatabase =
    Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), ShoppingDatabase::class.java)
        .allowMainThreadQueries()
        .build()
