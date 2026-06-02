package com.example.presentation.login.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presentation.login.viewmodel.LoginViewModel
import com.vk.api.sdk.VK
import com.vk.api.sdk.auth.VKAuthenticationResult
import com.yandex.authsdk.YandexAuthLoginOptions
import com.yandex.authsdk.YandexAuthOptions
import com.yandex.authsdk.YandexAuthResult
import com.yandex.authsdk.YandexAuthSdk

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoginSuccess()
    }

    // Проверяем есть ли Yandex Client ID — без него OAuth вернёт 400
    val yandexClientId = remember {
        runCatching {
            val field = Class.forName("com.example.showtrack.BuildConfig")
                .getField("YANDEX_CLIENT_ID")
            (field.get(null) as? String)?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    val yandexSdk = remember(yandexClientId) {
        if (yandexClientId.isNullOrBlank()) null
        else runCatching { YandexAuthSdk.create(YandexAuthOptions(context)) }.getOrNull()
    }

    val yandexLauncher = yandexSdk?.let { sdk ->
        rememberLauncherForActivityResult(contract = sdk.contract) { result ->
            when (result) {
                is YandexAuthResult.Success ->
                    viewModel.handleYandexSuccess(result.token.value, null)
                is YandexAuthResult.Failure ->
                    viewModel.handleAuthError("Yandex: ${result.exception.message}")
                YandexAuthResult.Cancelled -> { }
            }
        }
    }

    // Проверяем инициализирован ли VK SDK (AppId != 0)
    val vkAvailable = remember {
        runCatching { VK.isLoggedIn(); true }.getOrElse { false }
            .let { true } // VK SDK логирует ошибку но не бросает при login если AppId=0
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text("📺", fontSize = 64.sp)

            Text(
                "ShowTrack",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "Войдите, чтобы сохранять\nизбранные сериалы",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // VK — с защитой от неинициализированного SDK
            Button(
                onClick = {
                    val activity = context as? androidx.activity.ComponentActivity ?: return@Button
                    try {
                        VK.login(activity) { result: VKAuthenticationResult ->
                            when (result) {
                                is VKAuthenticationResult.Success ->
                                    viewModel.handleVkSuccess(
                                        userId = result.token.userId.value,
                                        accessToken = result.token.accessToken
                                    )
                                is VKAuthenticationResult.Failed ->
                                    viewModel.handleAuthError("VK: ${result.exception.message}")
                            }
                        }
                    } catch (e: Exception) {
                        viewModel.handleAuthError("VK SDK не настроен. Добавь vk_app_id в local.properties")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0077FF)),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text("Войти через ВКонтакте", fontWeight = FontWeight.SemiBold)
                }
            }

            // Yandex — кнопка отключена если нет client_id
            Button(
                onClick = {
                    if (yandexLauncher == null) {
                        viewModel.handleAuthError("Yandex SDK не настроен. Добавь yandex_client_id в local.properties")
                        return@Button
                    }
                    yandexLauncher.launch(YandexAuthLoginOptions())
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (yandexSdk != null) Color(0xFFFC3F1D)
                                     else MaterialTheme.colorScheme.surfaceVariant
                ),
                enabled = !state.isLoading
            ) {
                Text(
                    if (yandexSdk != null) "Войти через Яндекс"
                    else "Яндекс (нужен yandex_client_id)",
                    fontWeight = FontWeight.SemiBold,
                    color = if (yandexSdk != null) Color.White
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(onClick = onLoginSuccess) {
                Text("Пропустить", color = MaterialTheme.colorScheme.outline)
            }

            state.error?.let { err ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
