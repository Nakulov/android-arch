package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.container.InjectedContainerScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявляет контейнер со своим классом, которому при открытии не нужны данные.
 *
 * ### Когда
 * У контейнера есть свой код или общий с другими контейнерами базовый класс. Контейнеру без своего кода класс не нужен.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param C класс контейнера с `@Inject`, наследник [InjectedContainerScreen]
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @return объявление для [ScreenEntry]
 */
public fun <
    R : Route,
    S : ContainerStacks<R>,
    C : InjectedContainerScreen<*, *, *, *, *>,
    > createCustomContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
): CustomContainerDeclaration<R, Unit, S, C> {
    return CustomContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction = { _ -> },
    )
}

/**
 * Объявляет контейнер со своим классом, который при открытии получает данные [P].
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда контейнер открывается, и ещё раз — после убийства процесса. Поэтому результат
 * должен зависеть только от маршрута. Данные получают через `@Inject` и класс контейнера, и его части. Стеки [P] не
 * получают: они созданы раньше, маршрут им передаёт `createStartRoutes`.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val filterEntry = createCustomContainerEntry<FilterRoute, FilterStacks, FilterParams, FilterScreen>(
 *     paramsFunction = { route -> FilterParams(route.category) },
 * )
 * ```
 *
 * @param R маршрут контейнера, класс с `@Serializable`
 * @param S стеки контейнера, класс с `@Inject`
 * @param P данные контейнера; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param C класс контейнера с `@Inject`, наследник [InjectedContainerScreen]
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
    C : InjectedContainerScreen<*, *, *, *, *>,
    > createCustomContainerEntry(
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
    paramsFunction: (R) -> P,
): CustomContainerDeclaration<R, P, S, C> {
    return CustomContainerDeclaration(
        stackBack,
        transitions,
        paramsFunction,
    )
}
