package io.github.nakulov.strata.dagger.ksp

import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider

/**
 * Точка входа процессора. KSP находит её сам, когда модуль подключает `strata-dagger-ksp`. По каждому объявлению с
 * `@ScreenEntry` процессор создаёт модуль Dagger, который открывает экран. Для компонента с `@StrataApp` он создаёт
 * `StrataAppModule` со всеми экранами приложения.
 *
 * ### Пример
 * ```
 * dependencies {
 *     ksp("io.github.nakulov.strata:strata-dagger-ksp:<версия>")
 * }
 * ```
 */
public class ScreenEntryProcessorProvider : SymbolProcessorProvider {

    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor {
        return ScreenEntryProcessor(
            environment.codeGenerator,
            environment.logger,
            environment.options,
        )
    }
}
