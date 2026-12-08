package com.holianska.recipeapp.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<ShiftsDatabase> {
    // та сама тека, що й для KSafe
    val dir = File(System.getProperty("user.home"), ".volunteer_shifts").apply { mkdirs() }
    val dbFile = File(dir, DATABASE_FILE_NAME)
    return Room.databaseBuilder<ShiftsDatabase>(name = dbFile.absolutePath)
}