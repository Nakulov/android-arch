// Плагины build-logic подключают Kotlin и AGP по id: их классы должны быть на classpath корня, иначе каждый
// модуль загрузит свою копию плагина.
plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
}
