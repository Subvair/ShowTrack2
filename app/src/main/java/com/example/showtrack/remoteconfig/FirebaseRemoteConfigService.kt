package com.example.showtrack.remoteconfig

import android.util.Log
import com.example.showtrack.R
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import kotlinx.coroutines.tasks.await

/**
 * Пункт 5: Реализация RemoteConfigService через Firebase Remote Config.
 *
 * minimumFetchIntervalInSeconds:
 * - 0 для разработки (немедленное обновление)
 * - >= 3600 для продакшна (лимит: не более 5 запросов/час с одного устройства)
 */
class FirebaseRemoteConfigService : RemoteConfigService {

    companion object {
        private const val TAG = "RemoteConfig"
        private const val KEY_WELCOME_BANNER = "welcome_banner_text"
        private const val KEY_TOP_WEEK = "is_top_week_enabled"
        private const val KEY_MAX_SHOWS = "max_shows_per_page"
    }

    private val remoteConfig = Firebase.remoteConfig

    init {
        val settings = remoteConfigSettings {
            // Для разработки: 0 — немедленная загрузка
            // В продакшне: minimumFetchIntervalInSeconds = 3600
            minimumFetchIntervalInSeconds = 0
        }
        remoteConfig.setConfigSettingsAsync(settings)
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
    }

    /**
     * Загружает конфигурацию с сервера и сразу активирует её.
     * Возвращает true если конфигурация обновилась.
     */
    override suspend fun fetchAndActivate(): Boolean {
        return try {
            remoteConfig.fetchAndActivate().await()
        } catch (e: Exception) {
            Log.w(TAG, "fetchAndActivate failed, using cached/default values", e)
            false
        }
    }

    override fun getWelcomeBannerText(): String =
        remoteConfig.getString(KEY_WELCOME_BANNER)

    override fun isTopWeekEnabled(): Boolean =
        remoteConfig.getBoolean(KEY_TOP_WEEK)

    override fun getMaxShowsPerPage(): Int =
        remoteConfig.getLong(KEY_MAX_SHOWS).toInt()
}
