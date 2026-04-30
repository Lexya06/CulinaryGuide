package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.general

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.app.repository.BaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

abstract class BaseViewModel<T:Any>(
    private val repo: BaseRepository<T>,
    private val initialValue: T
): ViewModel() {
    protected val _dataState = MutableStateFlow<DataState>(DataState.Loading)
    protected val _dataValue = MutableStateFlow(initialValue)
    val dataValue = _dataValue.asStateFlow()


    private fun loadData(){
        viewModelScope.launch {
            repo.getData().catch {
                e ->
                    _dataState.value = DataState.Error(e.message, _dataValue.value)

            }.collect {
                value -> _dataValue.value = value ?: initialValue
                _dataState.value = DataState.Success(_dataValue.value)
            }
        }
    }

    init {
        loadData()
    }

}