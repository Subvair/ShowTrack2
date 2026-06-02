package com.example.presentation.login.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.analytics.AnalyticsService
import com.example.core.auth.AuthService
import com.example.core.auth.AuthUser
import com.example.presentation.login.AuthServiceImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val isLoading: Boolean = false,
    val user: AuthUser? = null,
    val error: String? = null,
    val isLoggedIn: Boolean = false
)

/**
 * Пункт 2: LoginViewModel зависит только от AuthService — не от VK/Yandex SDK.
 * Пункт 1: Использует AnalyticsService для логирования событий авторизации.
 *
 * Запуск OAuth происходит в LoginScreen через ActivityResultLauncher.
 * Результат передаётся сюда через handleVkSuccess / handleYandexSuccess.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authService: AuthService,
    private val analytics: AnalyticsService
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // authService уже является AuthServiceImpl, кастим для доступа к save-методам
    private val authServiceImpl get() = authService as? AuthServiceImpl

    init {
        val savedUser = authService.getCurrentUser()
        if (savedUser != null) {
            _uiState.update { it.copy(user = savedUser, isLoggedIn = true) }
        }
    }

    /**
     * Вызывается из LoginScreen после успешного VK OAuth через ActivityResultLauncher
     */
    fun handleVkSuccess(userId: Long, accessToken: String) {
        viewModelScope.launch {
            val result = authServiceImpl?.saveVkUser(userId, accessToken)
            if (result != null) {
                val user = authService.getCurrentUser()
                _uiState.update { it.copy(user = user, isLoggedIn = true, isLoading = false, error = null) }
                // Пункт 1: логируем событие авторизации
                analytics.trackEvent("user_logged_in", mapOf("provider" to "vk"))
            }
        }
    }

    /**
     * Вызывается из LoginScreen после успешного Yandex OAuth через ActivityResultLauncher
     */
    fun handleYandexSuccess(accessToken: String, login: String?) {
        viewModelScope.launch {
            val result = authServiceImpl?.saveYandexUser(accessToken, login)
            if (result != null) {
                val user = authService.getCurrentUser()
                _uiState.update { it.copy(user = user, isLoggedIn = true, isLoading = false, error = null) }
                analytics.trackEvent("user_logged_in", mapOf("provider" to "yandex"))
            }
        }
    }

    fun handleAuthError(message: String) {
        _uiState.update { it.copy(error = message, isLoading = false) }
    }

    fun logout() {
        authService.logout()
        _uiState.update { LoginUiState() }
        analytics.trackEvent("user_logged_out")
    }
}
