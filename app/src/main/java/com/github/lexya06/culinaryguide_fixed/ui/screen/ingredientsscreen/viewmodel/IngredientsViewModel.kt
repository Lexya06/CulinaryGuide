package com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientsscreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.app.repository.auth.AuthRepository
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.repository.IngredientRepository
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.SyncManager
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource.RemoteDataSource
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.MyBackendSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IngredientsViewModel @Inject constructor(
    private val repository: IngredientRepository,
    connectivityObserver: ConnectivityObserver,
    private val syncManager: SyncManager,
    private val authRepository: AuthRepository
) : ViewModel() {

    val isAuthorized: StateFlow<Boolean> = authRepository.getCurrentUser()
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val isOffline: StateFlow<Boolean> = connectivityObserver.observe()
        .map { it != ConnectivityObserver.Status.Available }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortAscending = MutableStateFlow(true)
    val sortAscending = _sortAscending.asStateFlow()

    private val _pageSize = MutableStateFlow(20)

    @OptIn(ExperimentalCoroutinesApi::class)
    val ingredients: StateFlow<List<IngredientUiModel>> = combine(
        _searchQuery, _sortAscending, _pageSize
    ) { query, sortAscending, limit ->
        repository.observeFilteredAndPagedIngredients(query, sortAscending, limit, 0)
    }.flatMapLatest { it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChanged(query: String) { _searchQuery.value = query }
    fun toggleSortDirection() { _sortAscending.value = !_sortAscending.value }
    fun loadNextPage() { _pageSize.value += 20 }

    fun refresh() {
        if (isOffline.value) return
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

    fun deleteIngredient(ingredient: IngredientUiModel) {
        viewModelScope.launch {
            val deletedIng = ingredient.copy(syncStatus = SyncStatus.PENDING_DELETE)
            repository.update(deletedIng)
        }
    }
}