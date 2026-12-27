package io.github.nakulov.strata.dagger.stack

import kotlin.reflect.KClass

/**
 * Подключает модули Dagger к одному стеку. Их объекты видят только экраны этого стека.
 *
 * ### Как работает
 * Ставится на интерфейс, который наследует [Stack]. Объект с [StackScope] один на стек. Модули основного стека
 * подключает само приложение.
 *
 * ### Пример
 * ```
 * @StackModules(FilterStorageModule::class)
 * interface FilterStack : Stack
 * ```
 *
 * @property modules модули Dagger, которые нужны только этому стеку; могут быть `internal`
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class StackModules(
    vararg val modules: KClass<*>,
)
