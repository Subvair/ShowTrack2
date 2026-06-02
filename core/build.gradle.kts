plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.core"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    kotlinOptions { jvmTarget = "21" }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    // Пункт 2: EncryptedSharedPreferences для безопасного хранения токенов
    api(libs.security.crypto)
    // Пункт 2: VK и Yandex SDK нужны в core для AuthService интерфейса
    implementation(libs.vk.sdk)
    implementation(libs.yandex.login)
}
