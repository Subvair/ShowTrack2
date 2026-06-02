package com.example.showtrack.firestore

import android.util.Log
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Пункт 6: Хранение профиля пользователя и FCM-токенов в Cloud Firestore.
 *
 * Структура коллекции:
 * users/{userId} → UserProfile { name, email, fcmToken, updatedAt }
 *
 * При обновлении FCM-токена (onNewToken) автоматически обновляем поле
 * fcmToken в соответствующем документе пользователя.
 */
@Singleton
class FirestoreRepository @Inject constructor() {

    companion object {
        private const val TAG = "FirestoreRepo"
        private const val COLLECTION_USERS = "users"
    }

    private val db = Firebase.firestore

    /**
     * Пункт 6: Сохранение/обновление профиля пользователя.
     * Использует set() с merge=false — полная перезапись документа.
     * Для частичного обновления используется update().
     */
    fun saveUserProfile(
        userId: String,
        name: String,
        email: String?,
        fcmToken: String
    ) {
        val profile = hashMapOf(
            "name" to name,
            "email" to (email ?: ""),
            "fcmToken" to fcmToken,
            "updatedAt" to Date()
        )

        db.collection(COLLECTION_USERS)
            .document(userId)
            .set(profile)
            .addOnSuccessListener {
                Log.d(TAG, "Profile saved for userId=$userId")
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error saving profile", e)
            }
    }

    /**
     * Пункт 6: При обновлении FCM-токена (onNewToken) обновляем только
     * поле fcmToken — не перезаписываем весь документ.
     * Если документа нет — тихо игнорируем (токен запишется при сохранении профиля).
     */
    fun updateFcmToken(token: String) {
        // userId берём из токена-заглушки или из сохранённого состояния
        // В реальном приложении — из Firebase Auth currentUser.uid
        val userId = getUserIdFromPrefs() ?: run {
            Log.d(TAG, "No userId saved — skip FCM token update")
            return
        }

        db.collection(COLLECTION_USERS)
            .document(userId)
            .update(
                "fcmToken", token,
                "updatedAt", Date()
            )
            .addOnSuccessListener {
                Log.d(TAG, "FCM token updated in Firestore for $userId")
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "FCM token update failed (user may not exist yet)", e)
            }
    }

    /**
     * Пункт 6: Подписка на профиль в реальном времени через addSnapshotListener().
     * Вызывает callback при каждом изменении документа на сервере.
     *
     * ВАЖНО: возвращаем ListenerRegistration — вызвать .remove() в onDestroy()
     * для предотвращения утечки памяти.
     */
    fun observeUserProfile(
        userId: String,
        onUpdate: (UserProfileData?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return db.collection(COLLECTION_USERS)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Snapshot listen failed", error)
                    onError(error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val profile = UserProfileData(
                        name = snapshot.getString("name") ?: "",
                        email = snapshot.getString("email") ?: "",
                        fcmToken = snapshot.getString("fcmToken") ?: "",
                        updatedAt = snapshot.getDate("updatedAt")
                    )
                    onUpdate(profile)
                } else {
                    onUpdate(null)
                }
            }
    }

    /**
     * Одиночное чтение документа (без подписки).
     */
    fun getUserProfile(userId: String, onResult: (UserProfileData?) -> Unit) {
        db.collection(COLLECTION_USERS)
            .document(userId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    onResult(UserProfileData(
                        name = doc.getString("name") ?: "",
                        email = doc.getString("email") ?: "",
                        fcmToken = doc.getString("fcmToken") ?: "",
                        updatedAt = doc.getDate("updatedAt")
                    ))
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error reading profile", e)
                onResult(null)
            }
    }

    private fun getUserIdFromPrefs(): String? {
        // В реальном проекте: Firebase.auth.currentUser?.uid
        // Здесь берём из TokenRepository (stub userId из Yandex/VK auth)
        return null
    }
}

data class UserProfileData(
    val name: String,
    val email: String,
    val fcmToken: String,
    val updatedAt: Date?
)
