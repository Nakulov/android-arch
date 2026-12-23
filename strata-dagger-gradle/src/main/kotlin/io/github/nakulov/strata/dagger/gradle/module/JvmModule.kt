package io.github.nakulov.strata.dagger.gradle.module

internal class JvmModule : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(KotlinModule.KSP, KotlinModule.KSP_TEST).forEach { name -> nameConsumer(name) }
    }
}
