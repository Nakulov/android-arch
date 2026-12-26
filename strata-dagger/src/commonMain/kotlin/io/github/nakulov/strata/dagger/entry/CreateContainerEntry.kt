package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataContainerView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявляет контейнер, которому при открытии не нужны данные: экран, внутри которого открываются другие экраны.
 *
 * ### Когда
 * Нужны вкладки с общей панелью, список разделов или мастер. Экраны внутри контейнера объявляются отдельно.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, HomeViewModel>()
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param V View контейнера, класс с `@Inject`
 * @param VM ViewModel контейнера, класс с `@Inject`
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    S : ContainerStacks<R>,
    V : StrataContainerView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > createContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
): ContainerDeclaration<R, Unit, S, V, VM> {
    return ContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction = { _ -> },
    )
}

/**
 * Объявляет контейнер, который при открытии получает данные [P].
 *
 * ### Когда
 * Контейнеру нужно то, что указано в его маршруте. View, ViewModel и фичи контейнера получают [P] через `@Inject`, а
 * сам маршрут им не виден. Стеки [P] не получают: они созданы раньше, маршрут им передаёт `createStartRoutes`.
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда контейнер открывается, и ещё раз — после убийства процесса. Поэтому результат
 * должен зависеть только от маршрута.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val filterEntry =
 *     createContainerEntry<FilterRoute, FilterStacks, FilterParams, FilterView, FilterViewModel>(
 *         paramsFunction = { route -> FilterParams(route.category) },
 *     )
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param P данные контейнера; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param V View контейнера, класс с `@Inject`
 * @param VM ViewModel контейнера, класс с `@Inject`
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные контейнера по маршруту
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    S : ContainerStacks<R>,
    P : Any,
    V : StrataContainerView<*, *, *>,
    VM : StrataViewModel<*, *, *, *>,
    > createContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
    paramsFunction: (R) -> P,
): ContainerDeclaration<R, P, S, V, VM> {
    return ContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction,
    )
}
