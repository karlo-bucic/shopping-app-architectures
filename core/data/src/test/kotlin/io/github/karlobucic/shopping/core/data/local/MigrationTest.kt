package io.github.karlobucic.shopping.core.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import io.github.karlobucic.shopping.core.data.model.ItemUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

@RunWith(RobolectricTestRunner::class)
class MigrationTest {

    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun `old lists and items survive the update to version 2`() = runTest {
        createDatabase(version = 1) {
            execSQL("INSERT INTO shopping_group (id, name) VALUES (1, 'Hrana'), (2, 'Dom'), (7, 'Alati')")
            execSQL("INSERT INTO shopping_list (id, name, groupId, createdAt) VALUES (1, 'Roštilj', 1, 100)")
            execSQL("INSERT INTO shopping_item (id, listId, name, quantity, isBought) VALUES (1, 1, 'Meso', 2, 1)")
        }

        val database = Room.databaseBuilder(context, ShoppingDatabase::class.java, NAME)
            .addMigrations(MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        val item = ShoppingItemEntity(id = 1, listId = 1, name = "Meso", quantity = 2, isBought = true, unit = ItemUnit.PIECE)
        assertEquals(listOf(item), database.shoppingItemDao().observeByList(1).first())
        assertEquals("Roštilj", database.shoppingListDao().observeSummary(1).first()?.name)
        // The same colours the groups had when they were picked from the id.
        assertEquals(
            mapOf("Hrana" to 0, "Dom" to 1, "Alati" to 1),
            database.groupDao().observeAll().first().associate { it.name to it.colorIndex },
        )
        database.close()
    }

    /** Creates the database of an old app version from its exported Room schema. */
    private fun createDatabase(version: Int, fill: SQLiteDatabase.() -> Unit) {
        val schema = JSONObject(File("schemas/${ShoppingDatabase::class.java.name}/$version.json").readText())
            .getJSONObject("database")
        val file = context.getDatabasePath(NAME).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            schema.getJSONArray("entities").objects().forEach { entity ->
                val table = entity.getString("tableName")
                db.execSQL(entity.getString("createSql").replace(TABLE_NAME, table))
                entity.optJSONArray("indices")?.objects()?.forEach { index ->
                    db.execSQL(index.getString("createSql").replace(TABLE_NAME, table))
                }
            }
            val setup = schema.getJSONArray("setupQueries")
            repeat(setup.length()) { db.execSQL(setup.getString(it)) }
            db.version = version
            db.fill()
        }
    }

    private fun JSONArray.objects(): List<JSONObject> = List(length()) { getJSONObject(it) }

    private companion object {
        const val NAME = "migration-test.db"
        const val TABLE_NAME = "\${TABLE_NAME}"
    }
}
