package io.github.nakulov.strata.dagger.gradle.module

import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.Component
import com.android.build.api.variant.Variant
import org.gradle.api.Project

// Приложение или библиотека Android: Kotlin встроен в Android-плагин.
internal class AndroidModule(
    private val project: Project,
) : KotlinModule {

    override val dependencyConfiguration: String = KotlinModule.IMPLEMENTATION

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        listOf(
            KotlinModule.KSP,
            KotlinModule.KSP_TEST,
            "kspAndroidTest",
        ).forEach { name -> nameConsumer(name) }
    }

    override fun onCompilation(compilationConsumer: (ModuleCompilation) -> Unit) {
        val components = project.extensions
            .getByType(AndroidComponentsExtension::class.java)
        val allVariants = components.selector()
            .all()
        components.onVariants(allVariants) { variant ->
            project.afterEvaluate { sendCompilations(variant, compilationConsumer) }
        }
    }

    private fun sendCompilations(variant: Variant, compilationConsumer: (ModuleCompilation) -> Unit) {
        compilationConsumer(createCompilation(variant, isTest = false))
        variant.nestedComponents
            .forEach { component -> compilationConsumer(createCompilation(component, isTest = true)) }
    }

    private fun createCompilation(component: Component, isTest: Boolean): ModuleCompilation {
        val configuration = component.compileConfiguration
        return ModuleCompilation(
            classpathName = configuration.name,
            // kspDebugKotlin, kspDebugUnitTestKotlin.
            processorTaskName = component.computeTaskName(KotlinModule.KSP, subject = "Kotlin"),
            isTest = isTest,
        )
    }
}
