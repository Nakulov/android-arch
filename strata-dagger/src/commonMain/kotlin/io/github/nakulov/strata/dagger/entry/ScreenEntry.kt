package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.Stack
import kotlin.reflect.KClass

/**
 * Помечает объявление экрана. По нему `strata-dagger-ksp` создаёт модуль Dagger, который открывает экран.
 *
 * ### Как работает
 * Ставится на свойство верхнего уровня. Его значение создаёт функция объявления: [createScreenEntry] для экрана,
 * [createContainerEntry] для контейнера, [createCustomScreenEntry] и [createCustomContainerEntry] — для них же со своим
 * классом, [createNestedScreenEntry] и [createCustomNestedScreenEntry] — для экрана с данными своего контейнера. На
 * Android есть ещё `createActivityRouteEntry` — для маршрута, который открывает другую Activity.
 *
 * Имя модуля — из имени свойства: `searchEntry` → `SearchEntryModule`. В компонент приложения с `@StrataApp` модуль
 * попадает сам.
 *
 * Объекты из [modules] видит только этот экран: его View, ViewModel, Router и свой класс. Созданный модулем объект
 * с `@ScreenScope` живёт, пока экран есть в стеке. Тот же модуль у другого экрана создаст свои объекты.
 *
 * ### Пример
 * ```
 * @ScreenEntry(modules = [SearchFormatModule::class])
 * internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
 * ```
 *
 * @property modules модули Dagger, которые нужны только этому экрану; могут быть `internal`; по умолчанию своих модулей
 * у экрана нет
 * @property stack стек, в котором открывается экран; по умолчанию основной. Один маршрут можно объявить в нескольких
 * стеках, по одному объявлению на стек
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.BINARY)
public annotation class ScreenEntry(
    val modules: Array<KClass<*>> = [],
    val stack: KClass<out Stack> = MainStack::class,
)
