package io.github.nakulov.strata.dagger.gradle.module

// Конфигурация Gradle, из которой компилятор берёт зависимости.
internal data class CompileClasspath(
    val configurationName: String,
    val isTest: Boolean,
)
