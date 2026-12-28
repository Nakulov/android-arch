package io.github.nakulov.strata.dagger.gradle.module

// Модуль с Kotlin глазами плагина: одинаково для Kotlin Multiplatform, Android и Kotlin JVM.
internal interface KotlinModule {

    companion object {

        const val MULTIPLATFORM_PLUGIN = "org.jetbrains.kotlin.multiplatform"
        const val JVM_PLUGIN = "org.jetbrains.kotlin.jvm"
        const val ANDROID_APP_PLUGIN = "com.android.application"
        const val ANDROID_LIBRARY_PLUGIN = "com.android.library"

        val PLUGINS: List<String> = listOf(
            MULTIPLATFORM_PLUGIN,
            JVM_PLUGIN,
            ANDROID_APP_PLUGIN,
            ANDROID_LIBRARY_PLUGIN,
        )

        // Имена конфигураций, одинаковые в Kotlin JVM и в Android. С KSP начинаются и имена в Kotlin Multiplatform.
        const val IMPLEMENTATION = "implementation"
        const val KSP = "ksp"
        const val KSP_TEST = "kspTest"

        // С него начинается имя задачи компилятора; у задачи KSP на его месте — KSP.
        const val COMPILE = "compile"
    }

    // Куда модуль подключает strata-dagger.
    val dependencyConfiguration: String

    // Имена конфигураций KSP: по одной на платформу и на её тесты.
    fun onProcessorConfiguration(nameConsumer: (String) -> Unit)

    // Вызывает compilationConsumer, когда модуль уже настроен: раньше Kotlin и Android-плагин перезаписали бы атрибуты.
    fun onCompilation(compilationConsumer: (ModuleCompilation) -> Unit)
}
