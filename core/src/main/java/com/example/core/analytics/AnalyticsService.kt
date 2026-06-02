package com.example.core.analytics

/**
 * Пункт 1: Интерфейс-фасад для аналитики.
 *
 * ViewModel знает только об этом интерфейсе — не об AppMetrica напрямую.
 * Преимущества:
 * - Смена провайдера (AppMetrica → Firebase Analytics) затронет только реализацию
 * - ViewModel тестируется через FakeAnalyticsService без реального SDK
 */
interface AnalyticsService {
    fun trackEvent(name: String, params: Map<String, Any> = emptyMap())
    fun trackError(message: String, error: Throwable? = null)
    fun trackScreen(screenName: String)
}
