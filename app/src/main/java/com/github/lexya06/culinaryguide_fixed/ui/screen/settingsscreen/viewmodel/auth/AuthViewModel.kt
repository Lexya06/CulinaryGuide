package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.app.repository.auth.AuthRepository
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    connectivityObserver: ConnectivityObserver
) : ViewModel() {

    // Флаг для подавления автоматического входа при регистрации
    private val _suppressAutoLogin = MutableStateFlow(false)

    // Следим за текущим пользователем, пропуская его через фильтр
    val currentUser: StateFlow<String?> = combine(
        authRepository.getCurrentUser(),
        _suppressAutoLogin
    ) { user, isSuppressed ->
        // Если стоит блокировка (мы в процессе регистрации/выхода), принудительно отдаем null в UI
        if (isSuppressed) null else user
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val isNetworkAvailable: StateFlow<Boolean> = connectivityObserver.observe()
        .map { status -> status == ConnectivityObserver.Status.Available }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    fun sendOtp(email: String, isSignUp: Boolean) = viewModelScope.launch {
        _isLoading.value = true
        authRepository.sendOtpCode(email, isSignUp).onFailure {
            _errorMessage.value = it.message ?: it.localizedMessage
        }
        _isLoading.value = false
    }

    fun verifyOtp(email: String, code: String, isSignUp: Boolean) = viewModelScope.launch {
        _isLoading.value = true

        // Включаем "маску" ДО того, как SDK успеет авторизовать пользователя
        if (isSignUp) {
            _suppressAutoLogin.value = true
        }

        authRepository.verifyCode(email, code, isSignUp)
            .onSuccess {
                if (isSignUp) {
                    // Пользователь авторизован внутри SDK, но UI видит null благодаря маске.
                    authRepository.signOut()

                    // Теперь, когда сессия реально убита, снимаем маску.
                    // К этому моменту репозиторий уже сам будет отдавать null.
                    _suppressAutoLogin.value = false
                }
            }
            .onFailure {
                // Если произошла ошибка, не забываем снять маску
                if (isSignUp) {
                    _suppressAutoLogin.value = false
                }
                _errorMessage.value = it.message ?: it.localizedMessage
            }
        _isLoading.value = false
    }

    fun signOut() = viewModelScope.launch {
        _isLoading.value = true
        authRepository.signOut().onFailure {
            _errorMessage.value = it.message ?: it.localizedMessage
        }
        _isLoading.value = false
    }
}