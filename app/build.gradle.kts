// Подключаем плагины (применяем их к текущему модулю)
plugins {
    // Основной плагин для Android приложения
    // Создает APK, настраивает сборку, управляет ресурсами
    alias(libs.plugins.android.application)

    // Kotlin Android плагин - добавляет поддержку Kotlin в Android проекте
    // Позволяет писать код на Kotlin, подключает Kotlin стандартную библиотеку
    alias(libs.plugins.kotlin.android)

    // Kapt плагин - обработчик аннотаций для Kotlin
    // Используется Hilt и Room для генерации кода во время компиляции
    alias(libs.plugins.kotlin.ksp)

    // Compose Compiler - специальный компилятор для Compose
    // Он трансформирует @Composable функции в эффективный код для UI
    alias(libs.plugins.compose.compiler)

    // Hilt плагин - генерирует код для внедрения зависимостей
    alias(libs.plugins.hilt)

    // Serialization плагин - генерирует реализацию сериализатора объектов
    // Нужен для типобезопасных маршрутов
    alias(libs.plugins.kotlin.serialization)

}

android {
    namespace = "com.github.lexya06.culinaryguide_fixed"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.github.lexya06.culinaryguide_fixed"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    // ==================== CORE ANDROID ====================
    // Основные Android библиотеки
    implementation(libs.androidx.core.ktx)               // Расширения для Core Android на Kotlin
    implementation(libs.androidx.lifecycle.runtime.ktx)  // Lifecycle (управление жизненным циклом)
    implementation(libs.androidx.activity.compose)       // Интеграция Compose с Activity
    implementation(libs.androidx.core.splashscreen)      // Подключение библиотеки splashScreen для создания сплеша для старых и новых API



    // ==================== CAMERA ====================
    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)

    // ==================== COMPOSE ====================
    // BOM (Bill of Materials) - управляет версиями всех
    // Указываем один раз, и все соответствующие зависимости будут использовать совместимые версии
    implementation(platform(libs.androidx.compose.bom))
    // Основные Compose библиотеки (версии берет из BOM)
    implementation(libs.androidx.compose.ui)                       // Базовый UI фреймворк
    implementation(libs.androidx.compose.ui.graphics)              // Работа с графикой, иконками
    implementation(libs.androidx.compose.ui.tooling.preview)       // @Preview для быстрого просмотра UI
    implementation(libs.androidx.compose.material3)                // Material Design 3 компоненты
    implementation(libs.androidx.compose.material.icons.extended)  // Расширенные векторные иконки из Material
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.camera.core)

    // Debug библиотеки (подключаются только для debug сборки)
    debugImplementation(libs.androidx.compose.ui.tooling)        // Инструменты разработки (Layout Inspector)
    debugImplementation(libs.androidx.compose.ui.test.manifest)  // Для UI тестов

    // Test библиотеки
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)  // Тестирование Compose UI

    // ==================== HILT ====================
    // Hilt для внедрения зависимостей
    implementation(libs.androidx.hilt)                          // Обработка Hilt-аннотаций
    implementation(libs.androidx.hilt.navigation.compose)       // Интеграция Hilt с Compose Navigation
    ksp(libs.androidx.hilt.compiler)                           // Генератор кода

    // ==================== SUPABASE ====================
    // BOM (Bill of Materials) - управляет версиями всех
    // Указываем один раз, и все соответствующие зависимости будут использовать совместимые версии
    implementation(platform(libs.supabase.bom))
    implementation(libs.postgrest.kt)

    // ==================== SUPABASE ====================
    // BOM (Bill of Materials) - управляет версиями всех
    // Указываем один раз, и все соответствующие зависимости будут использовать совместимые версии
    implementation(platform(libs.ktor.bom))
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content)
    implementation(libs.ktor.serialization.kotlinx)
    implementation(libs.gotrue.kt)
    implementation(libs.realtime.kt)

    // ==================== ROOM ====================
    // Room для современной работы с SQLite
    implementation(libs.androidx.room.ktx)       // Работа с корутинами для запуска и Flow для получения данных
    implementation(libs.androidx.room)           // Обработка Room-аннотаций
    ksp(libs.androidx.room.compiler)            // Генератор кода

    // ==================== DATASTORE ====================
    // DataStore Preferences - для хранения настроек
    implementation(libs.androidx.datastore.preferences)

    // ==================== TEST ====================
    // Стандартные тесты
    testImplementation(libs.junit)                             // JUnit 4 для unit-тестов
    androidTestImplementation(libs.androidx.junit.ext)         // JUnit расширения для Android
    androidTestImplementation(libs.androidx.espresso.core)     // Espresso для UI тестов
    androidTestImplementation(platform(libs.androidx.compose.bom))  // BOM для тестов

    // ==================== NAVIGATION 3 ====================
    // Core Navigation 3 (обязательные)
    implementation(libs.androidx.navigation3.runtime)              // Ядро навигации: управление стеком экранов
    implementation(libs.androidx.navigation3.ui)                   // Compose UI компоненты: NavDisplay, Scene

    // ViewModel интеграция (рекомендуется)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)  // Привязка ViewModel к экрану в стеке

    // Kotlinx Serialization (обязательная для типобезопасных маршрутов)
    implementation(libs.kotlinx.serialization.core)                // Сериализация для @Serializable маршрутов

    // Coil для загрузки изображений по URL в Compose
    implementation(libs.coil.compose)

    // Retrofit для работы с сетью
    implementation(libs.retrofit) // основная библиотека
    implementation(libs.retrofit.converter.gson) // парсинг JSON

    // HTTP-логирование в Logcat
    implementation(libs.http.logging.interceptor)

    // Concurrent futures
    implementation(libs.concurrent.futures.ktx)

    // Guava
    implementation(libs.guava)
}