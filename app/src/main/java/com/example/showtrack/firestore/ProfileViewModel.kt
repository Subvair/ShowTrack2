package com.example.showtrack.firestore

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showtrack.messaging.PushMessagingService
import com.example.showtrack.remoteconfig.RemoteConfigService
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class ProfileUiState(
    val fcmToken: String = "",
    val userProfile: UserProfileData? = null,
    val welcomeBanner: String = "",
    val isTopWeekEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Пункт 5 + 6: ViewModel экрана профиля.
 * Загружает Remote Config и показывает данные из Firestore.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val firestoreRepository: FirestoreRepository,
    private val remoteConfigService: RemoteConfigService,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadFcmToken()
        loadRemoteConfig()
    }

    /**
     * Пункт 2: Получаем актуальный FCM-токен.
     * Два способа: FirebaseMessaging.getInstance().token (запрос) или
     * из SharedPreferences (сохранён в onNewToken).
     */
    private fun loadFcmToken() {
        viewModelScope.launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                sharedPreferences.edit().putString(PushMessagingService.KEY_FCM_TOKEN, token).apply()
                _uiState.update { it.copy(fcmToken = token) }
            } catch (e: Exception) {
                val saved = sharedPreferences.getString(PushMessagingService.KEY_FCM_TOKEN, "") ?: ""
                _uiState.update { it.copy(fcmToken = saved) }
            }
        }
    }

    /**
     * Пункт 5: Загружаем Remote Config и применяем значения.
     */
    private fun loadRemoteConfig() {
        viewModelScope.launch {
            remoteConfigService.fetchAndActivate()
            _uiState.update {
                it.copy(
                    welcomeBanner = remoteConfigService.getWelcomeBannerText(),
                    isTopWeekEnabled = remoteConfigService.isTopWeekEnabled()
                )
            }
        }
    }

    /**
     * Пункт 6: Сохранение профиля в Firestore.
     */
    fun saveProfile(userId: String, name: String, email: String) {
        val token = _uiState.value.fcmToken
        firestoreRepository.saveUserProfile(userId, name, email, token)
    }

    /**
     * Пункт 6: Загрузка профиля из Firestore.
     */
    fun loadProfile(userId: String) {
        _uiState.update { it.copy(isLoading = true) }
        firestoreRepository.getUserProfile(userId) { profile ->
            _uiState.update { it.copy(userProfile = profile, isLoading = false) }
        }
    }
}
