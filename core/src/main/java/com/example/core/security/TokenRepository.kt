package com.example.core.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Пункт 2: Безопасное хранилище токенов через EncryptedSharedPreferences.
 *
 * Под капотом: AES-256-GCM шифрование, мастер-ключ в Android Keystore.
 * Другие приложения НЕ могут прочитать эти данные.
 *
 * Чего НЕ делаем:
 * - SharedPreferences (незашифровано)
 * - Intent/Bundle (логируется системой)
 * - Log.d() (читается любым приложением)
 */
class TokenRepository(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "showtrack_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveUser(
        userId: String,
        userName: String,
        userEmail: String?,
        provider: String,
        accessToken: String
    ) {
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, userName)
            .putString(KEY_USER_EMAIL, userEmail)
            .putString(KEY_PROVIDER, provider)
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)
    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)
    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)
    fun getProvider(): String? = prefs.getString(KEY_PROVIDER, null)
    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_PROVIDER = "provider"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_SAVED_AT = "saved_at"
    }
}
