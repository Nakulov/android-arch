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
 * @property ownContainer полное имя ViewModel контейнера, если экран сам контейнер; иначе пусто
 * @property parentContainer полное имя ViewModel контейнера, данные которого нужны экрану; иначе пусто
 * @property uses полные имена классов, из которых собран экран: ViewModel и свой класс экрана. У маршрута в другую
 * Activity пусто
 */
@StrataDaggerGeneratedApi
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ModuleIndex(
    val module: KClass<*>,
    val route: KClass<*>,
    val entry: String,
    val stack: KClass<out Stack>,
    val ownContainer: String,
    val parentContainer: String,
    val uses: Array<String>,
)
