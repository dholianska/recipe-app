package com.holianska.recipeapp.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

// 2->3
@RenameColumn(tableName = "shifts", fromColumnName = "title", toColumnName = "name")
class Migration2To3 : AutoMigrationSpec

// 3->4
val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // 1. Нова таблиця (SQL з 4.json, під тимчасовою назвою)
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `volunteers_new` (`id` INTEGER NOT NULL, " +
                    "`name` TEXT NOT NULL, `color_index` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
        // 2. Копіювання з перетворенням: id зберігається, name і color_index обчислюються
        connection.execSQL(
            "INSERT INTO `volunteers_new` (`id`, `name`, `color_index`) " +
                    "SELECT `id`, 'Volunteer #' || `id`, `id` % 5 FROM `volunteers`"
        )
        // 3. Видалення старої таблиці
        connection.execSQL("DROP TABLE `volunteers`")
        // 4. Перейменування нової
        connection.execSQL("ALTER TABLE `volunteers_new` RENAME TO `volunteers`")
        // 5. Індекси: у volunteers їх немає (індекс volunteer_id належить shifts і лишився на місці)
    }
}