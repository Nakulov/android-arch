package io.github.nakulov.strata.dagger.gradle.module

import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation

internal fun isTest(compilation: KotlinCompilation<*>): Boolean {
    return compilation.name != KotlinCompilation.MAIN_COMPILATION_NAME
}
