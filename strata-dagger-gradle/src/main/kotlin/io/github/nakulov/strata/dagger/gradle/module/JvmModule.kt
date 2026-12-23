package io.github.nakulov.strata.dagger.gradle.module

internal class JvmModule : KotlinModule {

    override val dependencyConfiguration: String = "implementation"

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf("ksp", "kspTest").forEach { name -> nameConsumer(name) }
    }
}
