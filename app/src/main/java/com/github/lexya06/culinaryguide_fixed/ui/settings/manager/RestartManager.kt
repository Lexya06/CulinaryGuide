package com.github.lexya06.culinaryguide_fixed.ui.settings.manager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestartManager @Inject constructor() {
    private val _isRestarting = MutableStateFlow(false)
    val isRestarting: StateFlow<Boolean> = _isRestarting.asStateFlow()

    fun startRestart() {
        _isRestarting.value = true
    }

    fun finishRestart() {
        _isRestarting.value = false
    }
}