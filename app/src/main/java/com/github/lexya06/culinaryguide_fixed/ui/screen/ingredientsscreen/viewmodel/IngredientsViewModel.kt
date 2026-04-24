package com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.repository.IngredientRepository
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.SyncManager
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource.RemoteDataSource
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.MyBackendSource
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.SpoonacularSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IngredientsViewModel @Inject constructor(
    private val repository: IngredientRepository,
    connectivityObserver: ConnectivityObserver,
    @param:MyBackendSource private val remoteDataSource: RemoteDataSource,
    private val syncManager: SyncManager // <-- Внедряем SyncManager
) : ViewModel() {

    // --- Состояние сети ---
    val isOffline: StateFlow<Boolean> = connectivityObserver.observe()
        .map { it != ConnectivityObserver.Status.Available }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // --- Стейты фильтров для локальной БД ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortAscending = MutableStateFlow(true)
    val sortAscending = _sortAscending.asStateFlow()

    private val _pageSize = MutableStateFlow(20)

    // ЕДИНСТВЕННЫЙ ИСТОЧНИК ИСТИНЫ - Room
    @OptIn(ExperimentalCoroutinesApi::class)
    val ingredients: StateFlow<List<IngredientUiModel>> = combine(
        _searchQuery, _sortAscending, _pageSize
    ) { query, sortAscending, limit ->
        repository.observeFilteredAndPagedIngredients(query, sortAscending, limit, 0)
    }.flatMapLatest { it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- ЛОКАЛЬНЫЕ ДЕЙСТВИЯ ---
    fun onSearchQueryChanged(query: String) { _searchQuery.value = query }
    fun toggleSortDirection() { _sortAscending.value = !_sortAscending.value }
    fun loadNextPage() { _pageSize.value += 20 }

    // --- ГЛОБАЛЬНАЯ СИНХРОНИЗАЦИЯ ---
    fun refresh() {
        // Если метода forceCreate() в репозитории ингредиентов нет, удалите эту строку:
        //repository.forceCreate()

        if (isOffline.value) return // Если нет сети, даже не пытаемся синкать

        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                syncManager.syncNow()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    // --- УДАЛЕНИЕ ---
    fun deleteIngredient(ingredient: IngredientUiModel) {
        viewModelScope.launch {
            val deletedIng = ingredient.copy(syncStatus = SyncStatus.PENDING_DELETE)
            repository.update(deletedIng)

            if (!isOffline.value) { // Проверка на оффлайн
                try {
                    repository.deleteSmart(deletedIng)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // --- ПОДГРУЗКА ИЗ УДАЛЕННОЙ БД ПО ЗАПРОСУ ---
    fun fetchIngredientsFromRemote(query: String) {
        if (isOffline.value || query.isBlank()) return // Блокируем, если нет сети

        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val remoteIngredients = remoteDataSource.searchIngredients(query)

                remoteIngredients.forEach { remoteIng ->
                    // Используем ваш метод
                    if (!repository.existsById(remoteIng.id)) {
                        val cachedIng = remoteIng.copy(syncStatus = SyncStatus.SYNCED)
                        repository.saveAndGet(cachedIng)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}