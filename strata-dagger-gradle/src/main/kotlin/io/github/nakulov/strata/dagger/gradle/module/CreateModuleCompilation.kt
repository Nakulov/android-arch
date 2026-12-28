package io.github.nakulov.strata.dagger.gradle.module

import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation

// Имя задачи KSP строит из имени задачи компилятора: compileKotlinDesktop — kspKotlinDesktop.
internal fun createModuleCompilation(compilation: KotlinCompilation<*>): ModuleCompilation {
    val compileTaskName = compilation.compileKotlinTaskName
    return ModuleCompilation(
        classpathName = compilation.compileDependencyConfigurationName,
        compileTaskName = compileTaskName,
        processorTaskName = compileTaskName.replaceFirst(oldValue = "compile", KotlinModule.KSP),
        isTest = isTest(compilation),
    )
}
