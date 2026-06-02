package com.example.showtrack.messaging

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.showtrack.MainActivity
import com.example.showtrack.R
import com.example.showtrack.firestore.FirestoreRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Пункт 2: Сервис обработки FCM-событий.
 *
 * Зарегистрирован в AndroidManifest.xml с action com.google.firebase.MESSAGING_EVENT.
 * android:exported="false" — сервис недоступен другим приложениям.
 *
 * Два ключевых метода:
 * - onNewToken(): вызывается при генерации/обновлении FCM-токена
 * - onMessageReceived(): вызывается для всех сообщений в foreground
 *   и только для Data Messages в background
 */
@AndroidEntryPoint
class PushMessagingService : FirebaseMessagingService() {

    @Inject lateinit var firestoreRepository: FirestoreRepository
    @Inject lateinit var sharedPreferences: SharedPreferences

    companion object {
        const val CHANNEL_ID = "showtrack_push_channel"
        const val CHANNEL_NAME = "Уведомления ShowTrack"
        const val TAG = "FCMService"
        const val KEY_FCM_TOKEN = "fcm_token"
    }

    /**
     * Пункт 2: Вызывается при каждой генерации нового FCM-токена.
     * Токен нестабилен — может измениться при переустановке, восстановлении из бэкапа,
     * очистке данных или плановой ротации провайдера.
     *
     * Сохраняем в SharedPreferences и отправляем в Firestore.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM Token updated: $token")

        // Сохраняем токен локально
        sharedPreferences.edit().putString(KEY_FCM_TOKEN, token).apply()

        // Пункт 6: Обновляем токен в Firestore
        firestoreRepository.updateFcmToken(token)
    }

    /**
     * Пункт 3: Обработка входящих сообщений.
     *
     * Вызывается ВСЕГДА в foreground.
     * В background — только для Data Message (без notification-блока).
     * Notification Message в background обрабатывается системой автоматически.
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Message from: ${remoteMessage.from}")

        // Data Message — кастомная логика, работает в обоих состояниях
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Data payload: ${remoteMessage.data}")
            handleDataMessage(remoteMessage.data)
        }

        // Notification Message — попадает сюда ТОЛЬКО в foreground
        // В background система сама создаёт нотификацию из notification-блока
        remoteMessage.notification?.let { notification ->
            showNotification(
                title = notification.title ?: "ShowTrack",
                body = notification.body ?: "",
                data = remoteMessage.data
            )
        }
    }

    private fun handleDataMessage(data: Map<String, String>) {
        val title = data["title"] ?: return
        val body = data["body"] ?: return
        showNotification(title, body, data)
    }

    /**
     * Пункт 3: Создание нотификации с каналом (обязательно для API >= 26).
     * Нотификация открывает MainActivity с данными из data-блока через Intent.
     */
    private fun showNotification(
        title: String,
        body: String,
        data: Map<String, String> = emptyMap()
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            // Передаём данные из data-блока в Intent
            data.forEach { (key, value) -> putExtra(key, value) }
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        // Пункт 4: Канал уведомлений — обязателен для Android 8.0+ (API 26)
        // Идемпотентная операция — повторный вызов безвреден
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о новых сериалах и событиях"
            }
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }
}
