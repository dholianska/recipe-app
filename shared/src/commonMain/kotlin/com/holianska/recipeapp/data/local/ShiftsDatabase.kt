package com.holianska.recipeapp.data.local

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.holianska.recipeapp.data.local.dao.ShiftDao
import com.holianska.recipeapp.data.local.dao.VolunteerDao
import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.data.local.entity.VolunteerEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import androidx.room3.AutoMigration

const val DATABASE_FILE_NAME = "volunteer_shifts.db"

@Database(
    entities = [VolunteerEntity::class, ShiftEntity::class],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
    ],
)
@ConstructedBy(ShiftsDatabaseConstructor::class)
abstract class ShiftsDatabase : RoomDatabase() {
    abstract fun volunteerDao(): VolunteerDao
    abstract fun shiftDao(): ShiftDao
}

// Реалізацію (actual) для кожної платформи генерує компілятор Room
@Suppress("KotlinNoActualForExpect")
expect object ShiftsDatabaseConstructor : RoomDatabaseConstructor<ShiftsDatabase> {
    override fun initialize(): ShiftsDatabase
}

/** Спільне налаштування бази; від платформи залежить лише builder (місце файлу). */
fun getRoomDatabase(builder: RoomDatabase.Builder<ShiftsDatabase>): ShiftsDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .addMigrations(MIGRATION_3_4) // автоміграції реєструвати не потрібно
        .build()