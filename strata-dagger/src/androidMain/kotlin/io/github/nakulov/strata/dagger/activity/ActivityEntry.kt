package io.github.nakulov.strata.dagger.activity

import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.Stack
import kotlin.reflect.KClass

/**
 * Помечает Activity, части которой создаёт Dagger. По ней `strata-dagger-ksp` создаёт граф Activity.
 *
 * ### Как работает
 * Ставится на класс, который наследует [InjectedActivity]. Приложение с `@StrataApp` находит его само, в каком бы
 * модуле он ни лежал. ViewModel, View и Router Activity видят общие объекты стека [stack] и объекты из [modules].
 *
 * ### Пример
 * ```
 * @ActivityEntry(stack = FilterStack::class, modules = [FilterFormatModule::class])
 * internal class FilterActivity :
 *     InjectedActivity<FilterViewState, NoEvents, FilterActions, FilterRouter, FilterView, FilterViewModel>(
 *         FilterViewModel::class,
 *     ) {
 *
 *     override val startRoute: Route = FilterRoute
 * }
 * ```
 *
 * @property stack стек, экраны которого открывает Activity; по умолчанию основной
 * @property modules модули Dagger, которые нужны только этой Activity; могут быть `internal`; по умолчанию своих
 * модулей у Activity нет
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class ActivityEntry(
    val stack: KClass<out Stack> = MainStack::class,
    val modules: Array<KClass<*>> = [],
)
