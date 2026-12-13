// Плагины build-logic подключают Kotlin, AGP, Compose и standards.kotlin по id: их классы должны быть на classpath
// корня, иначе каждый модуль загрузит свою копию плагина.
plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.standards.kotlin) apply false
}
