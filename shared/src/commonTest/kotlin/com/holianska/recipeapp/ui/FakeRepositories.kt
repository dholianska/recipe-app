package com.holianska.recipeapp.ui

import com.holianska.recipeapp.domain.OnboardingRepository
import com.holianska.recipeapp.domain.auth.AuthRepository
import com.holianska.recipeapp.domain.auth.LoginResult
import com.holianska.recipeapp.domain.profile.ProfileRepository
import com.holianska.recipeapp.domain.profile.User
import com.holianska.recipeapp.domain.profile.UserResult
import com.holianska.recipeapp.domain.shifts.SavedShiftsRepository
import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.domain.shifts.ShiftsPage
import com.holianska.recipeapp.domain.shifts.ShiftsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeAuthRepository : AuthRepository {
    var loginResult: LoginResult = LoginResult.Success
    var authorized = false
    var loginCalls = 0
    var logoutCalls = 0

    override suspend fun login(username: String, password: String): LoginResult {
        loginCalls++
        return loginResult
    }

    override suspend fun isAuthorized() = authorized

    override suspend fun logout() {
        logoutCalls++
    }
}

class FakeProfileRepository : ProfileRepository {
    var result: UserResult = UserResult.Success(User("emilys", "Emily", "Johnson"))

    override suspend fun getCurrentUser() = result
}

class FakeOnboardingRepository : OnboardingRepository {
    var completed = false

    override fun isOnboardingCompleted() = completed

    override fun setOnboardingCompleted(completed: Boolean) {
        this.completed = completed
    }
}

class FakeShiftsRepository : ShiftsRepository {
    override suspend fun getShifts(limit: Int, skip: Int): Result<ShiftsPage> =
        Result.success(ShiftsPage(items = emptyList(), total = 0, hasMore = false))
}

/** Імітує базу: toggleSaved додає зміну або видаляє, якщо вона вже є. */
class FakeSavedShiftsRepository : SavedShiftsRepository {
    private val saved = MutableStateFlow<List<Shift>>(emptyList())

    override fun observeSavedShifts(): Flow<List<Shift>> = saved

    override fun observeSavedIds(): Flow<Set<Int>> = saved.map { list -> list.map { it.id }.toSet() }

    override fun observeSavedVolunteersCount(): Flow<Int> =
        saved.map { list -> list.map { it.volunteerId }.toSet().size }

    override suspend fun toggleSaved(shift: Shift) = saved.update { list ->
        if (list.any { it.id == shift.id }) list.filterNot { it.id == shift.id } else list + shift
    }
}