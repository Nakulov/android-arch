package io.github.nakulov.strata.dagger.gradle.module

// Приложение или библиотека Android: Kotlin встроен в Android-плагин.
internal class AndroidModule : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(
            KotlinModule.KSP,
            KotlinModule.KSP_TEST,
            "kspAndroidTest",
        ).forEach { name -> nameConsumer(name) }
    }
}
