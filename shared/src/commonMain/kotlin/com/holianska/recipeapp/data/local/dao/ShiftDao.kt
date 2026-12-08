package com.holianska.recipeapp.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.data.local.entity.VolunteerEntity
import com.holianska.recipeapp.data.local.relation.ShiftWithVolunteer
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftDao {

    @Insert
    suspend fun insert(shift: ShiftEntity): Long

    // IGNORE: волонтер міг бути збережений раніше разом з іншою зміною
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVolunteer(volunteer: VolunteerEntity): Long

    @Update
    suspend fun update(shift: ShiftEntity): Int

    @Query("DELETE FROM shifts WHERE id = :id")
    suspend fun deleteById(id: Int): Int

    @Query("SELECT * FROM shifts ORDER BY id")
    fun observeAll(): Flow<List<ShiftEntity>>

    @Query("SELECT id FROM shifts")
    fun observeIds(): Flow<List<Int>>

    @Transaction
    @Query("SELECT * FROM shifts ORDER BY saved_at DESC")
    fun observeShiftsWithVolunteer(): Flow<List<ShiftWithVolunteer>>

    @Transaction
    suspend fun toggle(volunteer: VolunteerEntity, shift: ShiftEntity) {
        if (deleteById(shift.id) == 0) {
            insertVolunteer(volunteer)
            insert(shift)
        }
    }
}