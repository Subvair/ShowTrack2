package com.example.presentation.login

import android.content.Context
import com.example.core.auth.*
import com.example.core.security.TokenRepository

/**
 * Пункт 2: Реализация AuthService.
 *
 * VK SDK 4.x и Yandex LoginSDK 3.x требуют ActivityResultLauncher,
 * который регистрируется в Activity/Fragment, а не в сервисном классе.
 * Поэтому AuthServiceImpl отвечает за:
 *  - хранение и чтение токенов (EncryptedSharedPreferences)
 *  - преобразование SDK-токенов в собственные модели User
 *  - logout
 *
 * Сама процедура запуска OAuth (VK.login / Yandex intent) выполняется
 * непосредственно в LoginScreen через ActivityResultLauncher,
 * а результат передаётся обратно через saveVkUser() / saveYandexUser().
 *
 * LoginViewModel зависит только от интерфейса AuthService — не знает ни о
 * VK SDK, ни о Yandex SDK, ни о деталях хранения.
 */
class AuthServiceImpl(
    private val context: Context,
    private val tokenRepository: TokenRepository
) : AuthService {

    /**
     * Сохраняет пользователя после успешного VK OAuth.
     * Вызывается из LoginScreen когда ActivityResultLauncher получил токен VK.
     */
    fun saveVkUser(userId: Long, accessToken: String): AuthResult {
        val user = AuthUser(
            id = userId.toString(),
            name = "VK User $userId",
            email = null,
            avatarUrl = null,
            provider = AuthProvider.VK
        )
        tokenRepository.saveUser(
            userId = user.id,
            userName = user.name,
            userEmail = null,
            provider = AuthProvider.VK.name,
            accessToken = accessToken
        )
        return AuthResult.Success(user)
    }

    /**
     * Сохраняет пользователя после успешного Yandex OAuth.
     * Вызывается из LoginScreen когда ActivityResultLauncher получил токен Yandex.
     */
    fun saveYandexUser(accessToken: String, login: String?): AuthResult {
        val user = AuthUser(
            id = accessToken.take(8),
            name = login ?: "Yandex User",
            email = null,
            avatarUrl = null,
            provider = AuthProvider.YANDEX
        )
        tokenRepository.saveUser(
            userId = user.id,
            userName = user.name,
            userEmail = null,
            provider = AuthProvider.YANDEX.name,
            accessToken = accessToken
        )
        return AuthResult.Success(user)
    }

    // AuthService интерфейс — для совместимости с LoginViewModel
    // Реальный запуск OAuth происходит в LoginScreen через launcher
    override suspend fun loginWithVk(activity: android.app.Activity): AuthResult =
        AuthResult.Cancelled // запуск через VkAuthLauncher в LoginScreen

    override suspend fun loginWithYandex(activity: android.app.Activity): AuthResult =
        AuthResult.Cancelled // запуск через YandexAuthLauncher в LoginScreen

    override fun logout() {
        tokenRepository.clear()
    }

    override fun getCurrentUser(): AuthUser? {
        val id = tokenRepository.getUserId() ?: return null
        val name = tokenRepository.getUserName() ?: return null
        val provider = tokenRepository.getProvider()
            ?.let { runCatching { AuthProvider.valueOf(it) }.getOrNull() }
            ?: return null
        return AuthUser(
            id = id, name = name,
            email = tokenRepository.getUserEmail(),
            avatarUrl = null, provider = provider
        )
    }

    override fun isLoggedIn(): Boolean = tokenRepository.isLoggedIn()
}
