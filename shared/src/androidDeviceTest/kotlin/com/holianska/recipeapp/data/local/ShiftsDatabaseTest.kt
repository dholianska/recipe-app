package com.holianska.recipeapp.data.local

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.holianska.recipeapp.data.local.entity.ShiftEntity
import com.holianska.recipeapp.data.local.entity.VolunteerEntity
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShiftsDatabaseTest {

    private lateinit var db: ShiftsDatabase

    private val volunteer7 = VolunteerEntity(id = 7, name = "Volunteer #7", colorIndex = 2)
    private val volunteer9 = VolunteerEntity(id = 9, name = "Volunteer #9", colorIndex = 4)

    private fun shift(id: Int, volunteerId: Int = 7, savedAt: Long = 0) = ShiftEntity(
        id = id,
        title = "Shift $id",
        isCompleted = false,
        volunteerId = volunteerId,
        savedAt = savedAt,
    )

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder<ShiftsDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun insertAndObserveShift() = runTest {
        db.volunteerDao().insert(volunteer7)
        db.shiftDao().insert(shift(1))

        val all = db.shiftDao().observeAll().first()

        assertEquals(listOf(1), all.map { it.id })
        assertEquals("Shift 1", all.first().title)
    }

    @Test
    fun deleteById_reportsDeletedRows() = runTest {
        db.volunteerDao().insert(volunteer7)
        db.shiftDao().insert(shift(1))

        assertEquals(1, db.shiftDao().deleteById(1))
        assertEquals(0, db.shiftDao().deleteById(1)) // другий раз видаляти нічого
        assertTrue(db.shiftDao().observeAll().first().isEmpty())
    }

    @Test
    fun shiftWithoutVolunteer_isRejectedByForeignKey() = runTest {
        assertFails { db.shiftDao().insert(shift(1, volunteerId = 404)) }
    }

    @Test
    fun deletingVolunteer_cascadesToHisShifts() = runTest {
        db.volunteerDao().insert(volunteer7)
        db.volunteerDao().insert(volunteer9)
        db.shiftDao().insert(shift(1, volunteerId = 7))
        db.shiftDao().insert(shift(2, volunteerId = 9))

        db.volunteerDao().delete(volunteer7)

        assertEquals(listOf(2), db.shiftDao().observeAll().first().map { it.id })
    }

    @Test
    fun relationOneToOne_shiftComesWithItsVolunteer() = runTest {
        db.volunteerDao().insert(volunteer7)
        db.shiftDao().insert(shift(1, volunteerId = 7))

        val item = db.shiftDao().observeShiftsWithVolunteer().first().single()

        assertEquals(1, item.shift.id)
        assertNotNull(item.volunteer)
        assertEquals("Volunteer #7", item.volunteer?.name)
    }

    @Test
    fun relationOneToMany_volunteerComesWithAllHisShifts() = runTest {
        db.volunteerDao().insert(volunteer7)
        db.volunteerDao().insert(volunteer9)
        db.shiftDao().insert(shift(1, volunteerId = 7))
        db.shiftDao().insert(shift(2, volunteerId = 7))
        db.shiftDao().insert(shift(3, volunteerId = 9))

        val result = db.volunteerDao().observeVolunteersWithShifts().first()

        assertEquals(listOf(7, 9), result.map { it.volunteer.id })
        assertEquals(listOf(2, 1), result.map { it.shifts.size })
    }

    @Test
    fun savedShifts_areOrderedFromNewestToOldest() = runTest {
        db.volunteerDao().insert(volunteer7)
        db.shiftDao().insert(shift(1, savedAt = 100))
        db.shiftDao().insert(shift(2, savedAt = 300))
        db.shiftDao().insert(shift(3, savedAt = 200))

        val ids = db.shiftDao().observeShiftsWithVolunteer().first().map { it.shift.id }

        assertEquals(listOf(2, 3, 1), ids)
    }

    @Test
    fun toggle_savesThenRemovesShift() = runTest {
        val dao = db.shiftDao()

        dao.toggle(volunteer7, shift(1, savedAt = 10))
        assertEquals(listOf(1), dao.observeIds().first())
        assertEquals(listOf(7), db.volunteerDao().observeAll().first().map { it.id })

        dao.toggle(volunteer7, shift(1, savedAt = 20))
        assertTrue(dao.observeIds().first().isEmpty())
    }
}