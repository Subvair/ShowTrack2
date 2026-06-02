import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kapt)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(file.inputStream())
}

// Безопасный парсинг vk_app_id: если не задан или не число — 0
val vkAppId: Int = localProperties["vk_app_id"]
    ?.toString()
    ?.trim()
    ?.toIntOrNull() ?: 0

android {
    namespace = "com.example.showtrack"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.showtrack"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "APPMETRICA_API_KEY",
            "\"${localProperties["appmetrica_api_key"] ?: ""}\"")
        buildConfigField("int", "VK_APP_ID", "$vkAppId")
        buildConfigField("String", "YANDEX_CLIENT_ID",
            "\"${localProperties["yandex_client_id"] ?: ""}\"")
        buildConfigField("String", "MAPKIT_API_KEY",
            "\"${localProperties["mapkit_api_key"] ?: ""}\"")

        manifestPlaceholders["MAPKIT_API_KEY"] = localProperties["mapkit_api_key"] ?: ""
        manifestPlaceholders["VK_APP_ID"] = vkAppId.toString()
        manifestPlaceholders["YANDEX_CLIENT_ID"] = localProperties["yandex_client_id"] ?: ""

        // VK SDK ищет integer-ресурс com_vk_sdk_AppId
        // При vkAppId=0 VK SDK логирует предупреждение но не крашится
        resValue("integer", "com_vk_sdk_AppId", "$vkAppId")
    }

    buildTypes {
        debug { isMinifyEnabled = false }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    kotlinOptions { jvmTarget = "21" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":presentation"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.material3)
    implementation(libs.material)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.appmetrica)
    implementation(libs.mapkit)

    // Лаба 7: Firebase — используем BOM для согласования версий
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.config)
    implementation(libs.firebase.firestore)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
}
