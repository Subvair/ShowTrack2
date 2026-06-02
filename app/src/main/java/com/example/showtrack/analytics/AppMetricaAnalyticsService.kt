package com.example.showtrack.analytics

import android.util.Log
import com.example.core.analytics.AnalyticsService
import io.appmetrica.analytics.AppMetrica

class AppMetricaAnalyticsService : AnalyticsService {

    override fun trackEvent(name: String, params: Map<String, Any>) {
        try {
            if (params.isEmpty()) AppMetrica.reportEvent(name)
            else AppMetrica.reportEvent(name, params.mapValues { it.value.toString() })
        } catch (e: Exception) {
            // AppMetrica не инициализирована (нет ключа) — пишем в лог
            Log.d("Analytics", "EVENT: $name | params: $params")
        }
    }

    override fun trackError(message: String, error: Throwable?) {
        try {
            AppMetrica.reportError(message, error)
        } catch (e: Exception) {
            Log.d("Analytics", "ERROR: $message")
        }
    }

    override fun trackScreen(screenName: String) {
        try {
            AppMetrica.reportEvent("screen_viewed", mapOf("screen_name" to screenName))
        } catch (e: Exception) {
            Log.d("Analytics", "SCREEN: $screenName")
        }
    }
}
