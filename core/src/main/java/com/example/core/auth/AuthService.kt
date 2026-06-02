package com.example.core.auth

import android.app.Activity

/**
 * Пункт 2: Интерфейс авторизации — LoginViewModel зависит только от него.
 * Никакого VK SDK или Yandex SDK в ViewModel.
 */
interface AuthService {
    suspend fun loginWithVk(activity: Activity): AuthResult
    suspend fun loginWithYandex(activity: Activity): AuthResult
    fun logout()
    fun getCurrentUser(): AuthUser?
    fun isLoggedIn(): Boolean
}
