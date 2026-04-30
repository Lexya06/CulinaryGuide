package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.general

sealed class DataState {
    object Loading: DataState()
    data class Success<T>(val data: T): DataState()
    data class Error<T>(val message: String?, val data: T): DataState()
}