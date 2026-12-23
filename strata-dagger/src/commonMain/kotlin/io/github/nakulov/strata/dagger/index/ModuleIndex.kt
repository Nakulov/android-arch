package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.reflect.KClass

/**
 * Указатель на модуль Dagger одного экрана. По указателям приложение находит экраны подключённых модулей.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель рядом с модулем экрана. Все указатели лежат в одном пакете, поэтому
 * приложению не нужно знать пакеты экранов.
 *
 * @property module модуль Dagger, который открывает экран
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ModuleIndex(
    val module: KClass<*>,
)
