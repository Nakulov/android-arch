package io.github.nakulov.strata.dagger.gradle.module

// Модуль с Kotlin глазами плагина: куда подключать библиотеку и процессор.
internal interface KotlinModule {

    companion object {

        const val JVM_PLUGIN = "org.jetbrains.kotlin.jvm"

        val PLUGINS: List<String> = listOf(element = JVM_PLUGIN)
    }

    // Куда модуль подключает strata-dagger.
    val dependencyConfiguration: String

    // Имена конфигураций KSP: по одной на платформу и на её тесты.
    fun onProcessorConfiguration(nameConsumer: (String) -> Unit)
}
