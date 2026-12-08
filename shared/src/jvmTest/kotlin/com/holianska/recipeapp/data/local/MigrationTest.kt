package com.holianska.recipeapp.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Rule

/**
 * Створює базу старої версії зі схеми в shared/schemas, виконує міграції
 * і дозволяє Room перевірити отриману структуру. Рядки вставляємо чистим SQL:
 * DAO завжди розраховані на найновішу схему.
 */
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = Files.createTempDirectory("migration-test").resolve("test.db"),
        driver = BundledSQLiteDriver(),
        databaseClass = ShiftsDatabase::class,
        databaseFactory = { ShiftsDatabaseConstructor.initialize() },
    )

    @Test
    fun migrate1To2_oldRowsGetDefaultSavedAt() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO volunteers (id) VALUES (7)")
            execSQL("INSERT INTO shifts (id, title, is_completed, volunteer_id) VALUES (1, 'Park clean-up', 0, 7)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(2)

        connection.querySingleRow("SELECT title, volunteer_id, saved_at FROM shifts WHERE id = 1") {
            assertEquals("Park clean-up", getText(0))
            assertEquals(7L, getLong(1))
            assertEquals(0L, getLong(2))
        }
        connection.close()
    }

    @Test
    fun migrate2To3_renamesTitleToNameAndKeepsData() = runTest {
        helper.createDatabase(2).apply {
            execSQL("INSERT INTO volunteers (id) VALUES (7)")
            execSQL("INSERT INTO shifts (id, title, is_completed, volunteer_id, saved_at) VALUES (1, 'Park clean-up', 1, 7, 500)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(3)

        connection.querySingleRow("SELECT name, is_completed, volunteer_id, saved_at FROM shifts WHERE id = 1") {
            assertEquals("Park clean-up", getText(0))
            assertEquals(1L, getLong(1))
            assertEquals(7L, getLong(2))
            assertEquals(500L, getLong(3))
        }
        connection.close()
    }

    @Test
    fun migrate3To4_derivesVolunteerFieldsAndKeepsRelations() = runTest {
        helper.createDatabase(3).apply {
            execSQL("INSERT INTO volunteers (id) VALUES (7)")
            execSQL("INSERT INTO volunteers (id) VALUES (13)")
            execSQL("INSERT INTO shifts (id, name, is_completed, volunteer_id, saved_at) VALUES (1, 'Park clean-up', 0, 7, 100)")
            execSQL("INSERT INTO shifts (id, name, is_completed, volunteer_id, saved_at) VALUES (2, 'Food bank', 1, 13, 200)")
            execSQL("INSERT INTO shifts (id, name, is_completed, volunteer_id, saved_at) VALUES (3, 'Shelter', 0, 7, 300)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        // дані перетворено правильно, id не змінилися
        connection.querySingleRow("SELECT name, color_index FROM volunteers WHERE id = 7") {
            assertEquals("Volunteer #7", getText(0))
            assertEquals(2L, getLong(1))
        }
        connection.querySingleRow("SELECT name, color_index FROM volunteers WHERE id = 13") {
            assertEquals("Volunteer #13", getText(0))
            assertEquals(3L, getLong(1))
        }
        // зв'язки зі shifts збереглися: каскад змін не видалив
        connection.querySingleRow("SELECT COUNT(*) FROM shifts") {
            assertEquals(3L, getLong(0))
        }
        connection.querySingleRow(
            "SELECT COUNT(*) FROM shifts s JOIN volunteers v ON v.id = s.volunteer_id WHERE v.id = 7"
        ) {
            assertEquals(2L, getLong(0))
        }
        connection.close()
    }

    @Test
    fun migrateAll_1To4_dataCreatedInV1IsVisibleInV4() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO volunteers (id) VALUES (7)")
            execSQL("INSERT INTO shifts (id, title, is_completed, volunteer_id) VALUES (1, 'Park clean-up', 0, 7)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow(
            "SELECT s.name, s.is_completed, s.saved_at, v.name, v.color_index " +
                    "FROM shifts s JOIN volunteers v ON v.id = s.volunteer_id WHERE s.id = 1"
        ) {
            assertEquals("Park clean-up", getText(0)) // перейменований стовпець (2 -> 3)
            assertEquals(0L, getLong(1))
            assertEquals(0L, getLong(2)) // значення за замовчуванням (1 -> 2)
            assertEquals("Volunteer #7", getText(3)) // обчислено міграцією 3 -> 4
            assertEquals(2L, getLong(4))
        }
        connection.close()
    }
}

internal fun SQLiteConnection.querySingleRow(sql: String, block: androidx.sqlite.SQLiteStatement.() -> Unit) {
    prepare(sql).use { statement ->
        assertTrue(statement.step(), "Expected a row for: $sql")
        statement.block()
    }
}