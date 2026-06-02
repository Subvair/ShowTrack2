package com.example.showtrack

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import com.example.showtrack.messaging.PushMessagingService
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.HiltAndroidApp
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig

/**
 * Пункт 1: AppMetrica — init в Application
 * Пункт 3: Notification Channel — создаём здесь чтобы канал существовал
 *          ДО первой попытки показа уведомления (идемпотентная операция)
 * Пункт 3: Yandex MapKit — init
 */
@HiltAndroidApp
class ShowTrackApp : Application() {

    override fun onCreate() {
        super.onCreate()
        initMapKit()
        initAppMetrica()
        initNotificationChannels()
    }

    private fun initMapKit() {
        val apiKey = BuildConfig.MAPKIT_API_KEY
        if (apiKey.isBlank() || apiKey.startsWith("ВАШ")) {
            Log.w("ShowTrackApp", "MAPKIT_API_KEY не задан — карта недоступна")
            return
        }
        try {
            MapKitFactory.setApiKey(apiKey)
            MapKitFactory.initialize(this)
        } catch (e: Exception) {
            Log.e("ShowTrackApp", "MapKit init failed: ${e.message}")
        }
    }

    private fun initAppMetrica() {
        val apiKey = BuildConfig.APPMETRICA_API_KEY
        if (apiKey.isBlank() || apiKey.startsWith("ВАШ")) {
            Log.w("ShowTrackApp", "APPMETRICA_API_KEY не задан — аналитика недоступна")
            return
        }
        try {
            val config = AppMetricaConfig.newConfigBuilder(apiKey).withLogs().build()
            AppMetrica.activate(applicationContext, config)
        } catch (e: Exception) {
            Log.e("ShowTrackApp", "AppMetrica init failed: ${e.message}")
        }
    }

    /**
     * Пункт 4: Создаём каналы уведомлений в Application.
     * Обязательно для Android 8.0+ (API 26).
     * Канал должен существовать ДО вызова NotificationManager.notify().
     * Повторный вызов createNotificationChannel() с теми же параметрами безвреден.
     */
    private fun initNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                PushMessagingService.CHANNEL_ID,
                PushMessagingService.CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о новых сериалах и событиях ShowTrack"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
}
