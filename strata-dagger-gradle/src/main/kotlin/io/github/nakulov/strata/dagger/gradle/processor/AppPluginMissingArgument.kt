package io.github.nakulov.strata.dagger.gradle.processor

import org.gradle.process.CommandLineArgumentProvider

// Настройка процессора: модуль не приложение, @StrataApp в нём — ошибка. Читает её AppGenerator в strata-dagger-ksp.
internal class AppPluginMissingArgument : CommandLineArgumentProvider {

    override fun asArguments(): Iterable<String> {
        return listOf(element = "strata.dagger.appPlugin=missing")
    }
}
