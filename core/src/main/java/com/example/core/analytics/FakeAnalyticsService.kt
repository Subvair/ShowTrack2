package com.example.core.analytics

import android.util.Log

/**
 * Пункт 1: Заглушка для unit-тестов и отладки.
 * Не обращается к AppMetrica — просто пишет в Log.d().
 * Используется в тестах вместо реального AppMetricaAnalyticsService.
 */
class FakeAnalyticsService : AnalyticsService {

    // Список записанных событий для проверки в тестах
    val recordedEvents = mutableListOf<Pair<String, Map<String, Any>>>()
    val recordedErrors = mutableListOf<Pair<String, Throwable?>>()
    val recordedScreens = mutableListOf<String>()

    override fun trackEvent(name: String, params: Map<String, Any>) {
        recordedEvents.add(name to params)
        Log.d("FakeAnalytics", "EVENT: $name | params: $params")
    }

    override fun trackError(message: String, error: Throwable?) {
        recordedErrors.add(message to error)
        Log.d("FakeAnalytics", "ERROR: $message | ${error?.message}")
    }

    override fun trackScreen(screenName: String) {
        recordedScreens.add(screenName)
        Log.d("FakeAnalytics", "SCREEN: $screenName")
    }

    fun clearAll() {
        recordedEvents.clear()
        recordedErrors.clear()
        recordedScreens.clear()
    }
}
