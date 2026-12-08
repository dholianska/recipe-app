package com.holianska.recipeapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import com.holianska.recipeapp.ui.common.isTwoPaneLayout
import com.holianska.recipeapp.ui.saved.SavedShiftsPane
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import recipeapp.shared.generated.resources.*

private const val TAB_SHIFTS = 0
private const val TAB_SAVED = 1

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val savedIds by viewModel.savedIds.collectAsState()
    val shifts = viewModel.shifts.collectAsLazyPagingItems()

    // Позиція прокручування живе тут, вище за панелі, тому не губиться,
    // коли список ховається під час перегляду деталей або вкладки перемикаються
    val listState = rememberLazyListState()

    // Вибрана зміна: зберігаємо лише id, він переживає поворот екрана
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    // Поточна вкладка нижньої навігації
    var currentTab by rememberSaveable { mutableStateOf(TAB_SHIFTS) }
    val isTwoPane = isTwoPaneLayout()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToAuth -> onNavigateToAuth()
                HomeEffect.NavigateToOnboarding -> onNavigateToOnboarding()
            }
        }
    }

    // Саму зміну шукаємо за id серед уже завантажених елементів
    val selectedShift = selectedId?.let { id ->
        shifts.itemSnapshotList.firstOrNull { it?.id == id }
    }

    // На вузькому екрані системна «назад» закриває деталі й повертає до списку
    BackHandler(enabled = currentTab == TAB_SHIFTS && !isTwoPane && selectedId != null) {
        selectedId = null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == TAB_SHIFTS,
                    onClick = { currentTab = TAB_SHIFTS },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(stringResource(Res.string.tab_shifts)) },
                )
                NavigationBarItem(
                    selected = currentTab == TAB_SAVED,
                    onClick = { currentTab = TAB_SAVED },
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    label = { Text(stringResource(Res.string.tab_saved)) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (currentTab) {
                // Сторінка 2: результат SQL-запиту до бази даних
                TAB_SAVED -> SavedShiftsPane()

                // Сторінка 1: список із мережі
                else -> when {
                    // Широкий екран (альбомна орієнтація, планшет): список і деталі поруч
                    isTwoPane -> Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        ShiftsListPane(
                            state = state,
                            shifts = shifts,
                            listState = listState,
                            selectedId = selectedId,
                            savedIds = savedIds,
                            onShiftClick = { selectedId = it.id },
                            onToggleSaved = viewModel::onToggleSaved,
                            onRefresh = { shifts.refresh() },
                            onIntent = viewModel::onIntent,
                            modifier = Modifier.weight(0.42f),
                        )
                        ShiftDetailPane(
                            shift = selectedShift,
                            showBack = false,
                            onBack = {},
                            modifier = Modifier.weight(0.58f),
                        )
                    }

                    // Вузький екран, зміну вибрано: тільки деталі
                    selectedId != null -> ShiftDetailPane(
                        shift = selectedShift,
                        showBack = true,
                        onBack = { selectedId = null },
                    )

                    // Вузький екран, зміну не вибрано: тільки список
                    else -> ShiftsListPane(
                        state = state,
                        shifts = shifts,
                        listState = listState,
                        selectedId = null,
                        savedIds = savedIds,
                        onShiftClick = { selectedId = it.id },
                        onToggleSaved = viewModel::onToggleSaved,
                        onRefresh = { shifts.refresh() },
                        onIntent = viewModel::onIntent,
                    )
                }
            }
        }
    }
}