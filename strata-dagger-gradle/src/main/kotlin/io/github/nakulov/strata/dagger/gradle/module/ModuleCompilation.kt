package io.github.nakulov.strata.dagger.gradle.module

// Одна компиляция модуля: конфигурация Gradle, из которой компилятор берёт зависимости, и задача KSP перед ним.
internal data class ModuleCompilation(
    val classpathName: String,
    val processorTaskName: String,
    val isTest: Boolean,
)
