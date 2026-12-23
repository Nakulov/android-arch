package io.github.nakulov.strata.dagger.gradle.module

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.jetbrains.kotlin.gradle.plugin.KotlinTarget

private const val ANDROID_TARGET_PLUGIN = "com.android.kotlin.multiplatform.library"
private val DAGGER_PLATFORMS = setOf(KotlinPlatformType.jvm, KotlinPlatformType.androidJvm)

internal class MultiplatformModule(
    private val project: Project,
) : KotlinModule {

    override val dependencyConfiguration: String = "commonMainImplementation"

    private val kotlin = project.extensions
        .getByType(KotlinMultiplatformExtension::class.java)
    private val targets = kotlin.targets
        .matching { target -> target.platformType in DAGGER_PLATFORMS }

    init {
        project.pluginManager
            .withPlugin(ANDROID_TARGET_PLUGIN) { enableAndroidJava(kotlin) }
    }

    override fun onProcessorConfiguration(nameConsumer: (String) -> Unit) {
        targets.configureEach { target ->
            target.compilations
                .configureEach { compilation -> nameConsumer(createProcessorName(target, compilation)) }
        }
    }

    override fun onCompilation(compilationConsumer: (ModuleCompilation) -> Unit) {
        project.afterEvaluate {
            targets.flatMap { target -> target.compilations }
                .forEach { compilation -> compilationConsumer(createModuleCompilation(compilation)) }
        }
    }

    // kspAndroid, kspAndroidHostTest, kspDesktop, kspDesktopTest: имена даёт KSP — платформа и компиляция.
    private fun createProcessorName(target: KotlinTarget, compilation: KotlinCompilation<*>): String {
        val suffix = if (isTest(compilation)) capitalize(compilation.name) else ""
        return KotlinModule.KSP + capitalize(target.targetName) + suffix
    }

    private fun capitalize(name: String): String {
        return name.replaceFirstChar { char -> char.uppercase() }
    }
}
