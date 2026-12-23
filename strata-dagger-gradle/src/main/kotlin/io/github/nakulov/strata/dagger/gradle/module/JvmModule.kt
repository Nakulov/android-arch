package io.github.nakulov.strata.dagger.gradle.module

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

internal class JvmModule(
    private val project: Project,
) : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(KotlinModule.KSP, KotlinModule.KSP_TEST).forEach { name -> nameConsumer(name) }
    }

    override fun onCompilation(compilationConsumer: (ModuleCompilation) -> Unit) {
        project.afterEvaluate { evaluated ->
            evaluated.extensions
                .getByType(KotlinJvmProjectExtension::class.java)
                .target
                .compilations
                .forEach { compilation -> compilationConsumer(createModuleCompilation(compilation)) }
        }
    }
}
