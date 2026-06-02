package com.example.showtrack.auth

import android.app.Activity
import com.example.core.analytics.FakeAnalyticsService
import com.example.core.auth.*
import com.example.presentation.login.viewmodel.LoginViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Пункт 2: Тесты LoginViewModel через FakeAuthService.
 * ViewModel не знает о VK/Yandex SDK — зависит только от AuthService.
 * Это позволяет легко тестировать без реального Android контекста.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeAuthService: FakeAuthService
    private lateinit var fakeAnalytics: FakeAnalyticsService
    private lateinit var viewModel: LoginViewModel

    private val mockActivity = mockk<Activity>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAuthService = FakeAuthService()
        fakeAnalytics = FakeAnalyticsService()
        viewModel = LoginViewModel(fakeAuthService, fakeAnalytics)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Тест: успешный вход через VK логирует user_logged_in с provider=vk
     */
    @Test
    fun `loginWithVk success logs user_logged_in with vk provider`() = runTest {
        // Given: VK вернёт успех
        fakeAuthService.nextResult = AuthResult.Success(
            AuthUser("123", "Test VK User", null, null, AuthProvider.VK)
        )

        // When
        viewModel.loginWithVk(mockActivity)
        advanceUntilIdle()

        // Then: состояние обновилось
        val state = viewModel.uiState.value
        assertTrue("Должен быть залогинен", state.isLoggedIn)
        assertEquals("Test VK User", state.user?.name)

        // Пункт 1: событие аналитики отправлено
        val event = fakeAnalytics.recordedEvents.find { it.first == "user_logged_in" }
        assertNotNull("Событие user_logged_in должно быть записано", event)
        assertEquals("vk", event!!.second["provider"])
    }

    /**
     * Тест: успешный вход через Yandex логирует user_logged_in с provider=yandex
     */
    @Test
    fun `loginWithYandex success logs user_logged_in with yandex provider`() = runTest {
        // Given
        fakeAuthService.nextResult = AuthResult.Success(
            AuthUser("456", "Test Yandex User", "test@yandex.ru", null, AuthProvider.YANDEX)
        )

        // When
        viewModel.loginWithYandex(mockActivity)
        advanceUntilIdle()

        // Then
        assertTrue(viewModel.uiState.value.isLoggedIn)
        val event = fakeAnalytics.recordedEvents.find { it.first == "user_logged_in" }
        assertEquals("yandex", event!!.second["provider"])
    }

    /**
     * Тест: ошибка авторизации показывает сообщение об ошибке
     */
    @Test
    fun `loginWithVk error shows error message`() = runTest {
        // Given
        fakeAuthService.nextResult = AuthResult.Error("VK auth failed")

        // When
        viewModel.loginWithVk(mockActivity)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse("Не должен быть залогинен", state.isLoggedIn)
        assertEquals("VK auth failed", state.error)
    }

    /**
     * Тест: выход из системы сбрасывает состояние и логирует событие
     */
    @Test
    fun `logout clears state and logs user_logged_out`() = runTest {
        // Given: пользователь залогинен
        fakeAuthService.nextResult = AuthResult.Success(
            AuthUser("123", "Test User", null, null, AuthProvider.VK)
        )
        viewModel.loginWithVk(mockActivity)
        advanceUntilIdle()

        // When
        viewModel.logout()

        // Then
        assertFalse(viewModel.uiState.value.isLoggedIn)
        assertNull(viewModel.uiState.value.user)
        assertTrue(fakeAnalytics.recordedEvents.any { it.first == "user_logged_out" })
    }
}

/**
 * Пункт 2: Тестовая заглушка AuthService — не вызывает реальные VK/Yandex SDK.
 * Аналог FakeAnalyticsService, но для авторизации.
 */
class FakeAuthService : AuthService {

    var nextResult: AuthResult = AuthResult.Cancelled
    private var currentUser: AuthUser? = null

    override suspend fun loginWithVk(activity: Activity): AuthResult {
        if (nextResult is AuthResult.Success) {
            currentUser = (nextResult as AuthResult.Success).user
        }
        return nextResult
    }

    override suspend fun loginWithYandex(activity: Activity): AuthResult {
        if (nextResult is AuthResult.Success) {
            currentUser = (nextResult as AuthResult.Success).user
        }
        return nextResult
    }

    override fun logout() {
        currentUser = null
    }

    override fun getCurrentUser(): AuthUser? = currentUser
    override fun isLoggedIn(): Boolean = currentUser != null
}
