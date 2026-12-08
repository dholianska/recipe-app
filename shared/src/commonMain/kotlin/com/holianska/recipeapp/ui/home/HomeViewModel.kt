package com.holianska.recipeapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.holianska.recipeapp.domain.profile.UserResult
import com.holianska.recipeapp.domain.usecase.GetCurrentUserUseCase
import com.holianska.recipeapp.domain.usecase.LogoutUseCase
import com.holianska.recipeapp.domain.usecase.SetOnboardingCompletedUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.holianska.recipeapp.domain.shifts.Shift
import com.holianska.recipeapp.domain.usecase.GetShiftsPageUseCase
import com.holianska.recipeapp.ui.home.paging.ShiftsPagingSource
import kotlinx.coroutines.flow.Flow
import com.holianska.recipeapp.domain.usecase.ObserveSavedShiftIdsUseCase
import com.holianska.recipeapp.domain.usecase.ToggleSavedShiftUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

private const val SHIFTS_PAGE_SIZE = 10
private const val SHIFTS_INITIAL_LOAD_SIZE = 20
class HomeViewModel(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val logout: LogoutUseCase,
    private val setOnboardingCompleted: SetOnboardingCompletedUseCase,
    private val getShiftsPage: GetShiftsPageUseCase,
    observeSavedShiftIds: ObserveSavedShiftIdsUseCase,
    private val toggleSavedShift: ToggleSavedShiftUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val shifts: Flow<PagingData<Shift>> = Pager(
        config = PagingConfig(
            pageSize = SHIFTS_PAGE_SIZE,
            initialLoadSize = SHIFTS_INITIAL_LOAD_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { ShiftsPagingSource(getShiftsPage) },
    ).flow.cachedIn(viewModelScope)

    // id змін, які вже лежать у базі: за ними малюємо стан кнопки збереження
    val savedIds: StateFlow<Set<Int>> = observeSavedShiftIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun onToggleSaved(shift: Shift) {
        viewModelScope.launch { toggleSavedShift(shift) }
    }

    init {
        loadUser()
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Retry -> loadUser()
            HomeIntent.SignOut -> viewModelScope.launch {
                logout()
                _effects.send(HomeEffect.NavigateToAuth)
            }
            HomeIntent.ResetOnboarding -> viewModelScope.launch {
                logout()
                setOnboardingCompleted(false)
                _effects.send(HomeEffect.NavigateToOnboarding)
            }
        }
    }

    private fun loadUser() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadFailed = false) }
            when (val result = getCurrentUser()) {
                is UserResult.Success ->
                    _state.update { it.copy(isLoading = false, user = result.user) }
                UserResult.Unauthorized -> {
                    // Сесія недійсна: чистимо токени й повертаємо на вхід
                    logout()
                    _effects.send(HomeEffect.NavigateToAuth)
                }
                UserResult.Failure ->
                    _state.update { it.copy(isLoading = false, loadFailed = true) }
            }
        }
    }
}