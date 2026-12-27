package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.Stack
import kotlin.reflect.KClass

/**
 * Указатель на модуль Dagger одного экрана. По указателям приложение находит экраны подключённых модулей.
 *
 * ### Как работает
 * `strata-dagger-ksp` создаёт указатель рядом с модулем экрана. Все указатели лежат в одном пакете, поэтому
 * приложению не нужно знать пакеты экранов. По [route] приложение при сборке находит маршрут, который объявлен дважды.
 *
 * @property module модуль Dagger, который открывает экран
 * @property route маршрут экрана
 * @property entry полное имя свойства с `@ScreenEntry`, например `search.searchEntry`; его называет текст ошибки
 * @property stack стек экрана
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ModuleIndex(
    val module: KClass<*>,
    val route: KClass<*>,
    val entry: String,
    val stack: KClass<out Stack>,
)
