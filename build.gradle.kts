// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Этот файл применяется ко всем модулям проекта

plugins {
    // Плагин для Android приложения (применяем в корне, чтобы дочерние модули могли его использовать)
    alias(libs.plugins.android.application) apply false

    // Плагин Kotlin для Android (apply false означает, что плагин загружен, но не применен)
    // Он будет применен в модуле app
    alias(libs.plugins.kotlin.android) apply false

    // Плагин kapt (Kotlin Annotation Processing Tool) - для обработки аннотаций
    // Нужен для Hilt, Room, и других библиотек, генерирующих код
    alias(libs.plugins.kotlin.ksp) apply false

    // Compose Compiler Plugin - специальный плагин для оптимизации Compose
    // Он обрабатывает аннотацию @Composable и генерирует оптимизированный код
    alias(libs.plugins.compose.compiler) apply false

    // Hilt плагин - для внедрения зависимостей
    // Он генерирует код для DI на основе аннотаций
    alias(libs.plugins.hilt) apply false

    // Serialization плагин - генерирует реализацию сериализатора объектов
    // Нужен для типобезопасных маршрутов
    alias(libs.plugins.kotlin.serialization) apply false
}