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

    override fun onCompileClasspath(classpathConsumer: (CompileClasspath) -> Unit) {
        val components = project.extensions
            .getByType(AndroidComponentsExtension::class.java)
        val allVariants = components.selector()
            .all()
        components.onVariants(allVariants) { variant ->
            project.afterEvaluate { sendClasspaths(variant, classpathConsumer) }
        }
    }

    private fun sendClasspaths(variant: Variant, classpathConsumer: (CompileClasspath) -> Unit) {
        classpathConsumer(createClasspath(variant, isTest = false))
        variant.nestedComponents
            .forEach { component -> classpathConsumer(createClasspath(component, isTest = true)) }
    }

    private fun createClasspath(component: Component, isTest: Boolean): CompileClasspath {
        val configuration = component.compileConfiguration
        return CompileClasspath(
            configurationName = configuration.name,
            isTest = isTest,
        )
    }
}
