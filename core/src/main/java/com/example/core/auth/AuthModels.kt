package com.example.core.auth

/**
 * Пункт 2: Собственные модели авторизации.
 * ViewModel работает с этими типами — не с типами VK SDK или Yandex SDK.
 * При смене SDK меняется только AuthServiceImpl, модели остаются.
 */
data class AuthUser(
    val id: String,
    val name: String,
    val email: String?,
    val avatarUrl: String?,
    val provider: AuthProvider
)

enum class AuthProvider(val displayName: String) {
    VK("ВКонтакте"),
    YANDEX("Яндекс")
}

sealed class AuthResult {
    data class Success(val user: AuthUser) : AuthResult()
    data class Error(val message: String) : AuthResult()
    data object Cancelled : AuthResult()
}
