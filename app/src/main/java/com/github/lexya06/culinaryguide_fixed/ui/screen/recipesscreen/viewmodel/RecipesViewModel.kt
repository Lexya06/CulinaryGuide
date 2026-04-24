package com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.repository.IngredientRepository
import com.github.lexya06.culinaryguide_fixed.model.database.repository.RecipeRepository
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
class RecipesViewModel @Inject constructor(
    private val repository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    @param:MyBackendSource private val remoteDataSource: RemoteDataSource,
    private val syncManager: SyncManager,
    connectivityObserver: ConnectivityObserver
) : ViewModel() {

    // --- Состояние сети ---
    val isOffline: StateFlow<Boolean> = connectivityObserver.observe()
        .map { it != ConnectivityObserver.Status.Available }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    // --- Стейт фильтров для локальной БД ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedIngredients = MutableStateFlow<List<String>>(emptyList())
    val selectedIngredients = _selectedIngredients.asStateFlow()

    private val _sortByTime = MutableStateFlow(false)
    val sortByTime = _sortByTime.asStateFlow()

    private val _sortAscending = MutableStateFlow(true)
    val sortAscending = _sortAscending.asStateFlow()

    private val _pageSize = MutableStateFlow(20)

    // Для выпадающего списка ингредиентов
    val allLocalIngredients = ingredientRepository.observeVisibleIngredients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ЕДИНСТВЕННЫЙ ИСТОЧНИК ИСТИНЫ - Room
    @OptIn(ExperimentalCoroutinesApi::class)
    val recipes: StateFlow<List<RecipeUiModel>> = combine(
        _searchQuery, _selectedIngredients, _sortByTime, _sortAscending, _pageSize
    ) { q, ings, sortT, sortA, limit ->
        repository.observeFilteredAndPagedRecipes(q, ings, sortT, sortA, limit, 0)
    }.flatMapLatest { it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 1. Обновление "своих" данных по свайпу
    fun refresh() {
        //repository.forceCreate()
        if (isOffline.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            syncManager.syncNow()
            _isRefreshing.value = false
        }
    }

    // 2. Локальная пагинация
    fun loadNextPage() { _pageSize.value += 20 }

    // 3. Сортировка
    fun toggleSortByTime() { _sortByTime.value = !_sortByTime.value }
    fun toggleSortDirection() { _sortAscending.value = !_sortAscending.value }

    // --- ЛОКАЛЬНЫЙ ПОИСК ---
    fun onSearchQueryChanged(query: String) { _searchQuery.value = query }
    fun addIngredientToFilter(name: String) {
        if (name !in _selectedIngredients.value) {
            _selectedIngredients.value += name
        }
    }
    fun removeIngredientFromFilter(name: String) {
        _selectedIngredients.value -= name
    }

    // --- ЯВНАЯ ПОДГРУЗКА РЕЦЕПТОВ ИЗ УДАЛЕННОЙ БД ---
    fun fetchRecipesFromRemote(query: String) {
        if (isOffline.value || query.isBlank()) return

        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val remote = remoteDataSource.searchRecipes(query)
                remote.forEach { remoteRecipe ->
                    // Проверяем легким запросом, есть ли он в базе
                    if (!repository.existsById(remoteRecipe.id)) {
                        val cachedRecipe = remoteRecipe.copy(syncStatus = SyncStatus.SYNCED)
                        repository.saveFullRecipe(cachedRecipe)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    // --- ЯВНАЯ ПОДГРУЗКА ИНГРЕДИЕНТОВ ИЗ УДАЛЕННОЙ БД ---
    fun fetchIngredientsFromRemote(query: String) {
        if (isOffline.value || query.isBlank()) return

        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val remoteIngredients = remoteDataSource.searchIngredients(query)
                remoteIngredients.forEach { remoteIng ->
                    // То же самое для ингредиентов
                    if (!ingredientRepository.existsById(remoteIng.id)) {
                        val cachedIng = remoteIng.copy(syncStatus = SyncStatus.SYNCED)
                        ingredientRepository.saveAndGet(cachedIng)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }
    // --- УДАЛЕНИЕ ---
    fun deleteRecipe(recipe: RecipeUiModel) {
        viewModelScope.launch {
            val deletedRecipe = recipe.copy(syncStatus = SyncStatus.PENDING_DELETE)
            repository.saveFullRecipe(deletedRecipe)

            if (!isOffline.value) {
                try {
                    repository.deleteSmart(deletedRecipe)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}