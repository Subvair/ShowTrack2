package com.example.showtrack.remoteconfig

/**
 * Пункт 5: Интерфейс-фасад над Firebase Remote Config.
 *
 * Аналогично AnalyticsService и AuthService — ViewModel и UI-слой
 * зависят только от этого интерфейса, не от Firebase SDK напрямую.
 * Замена Remote Config на другой провайдер затронет только реализацию.
 */
interface RemoteConfigService {
    suspend fun fetchAndActivate(): Boolean
    fun getWelcomeBannerText(): String
    fun isTopWeekEnabled(): Boolean
    fun getMaxShowsPerPage(): Int
}
