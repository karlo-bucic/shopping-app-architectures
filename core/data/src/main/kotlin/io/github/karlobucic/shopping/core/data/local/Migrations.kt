package io.github.karlobucic.shopping.core.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds item units and group colours. Old items are pieces and old groups keep the colour they got from their id. */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE shopping_item ADD COLUMN unit TEXT NOT NULL DEFAULT 'PIECE'")
        db.execSQL("ALTER TABLE shopping_group ADD COLUMN colorIndex INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE shopping_group SET colorIndex = (id - 1) % 5")
    }
}
