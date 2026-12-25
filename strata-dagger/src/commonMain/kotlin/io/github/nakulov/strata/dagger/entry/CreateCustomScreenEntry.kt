package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions

/**
 * Объявляет экран со своим классом, которому при открытии не нужны данные.
 *
 * ### Когда
 * У экрана есть свой код или общий с другими экранами базовый класс. Экрану без своего кода класс не нужен.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param S класс экрана с `@Inject`, наследник [InjectedScreen]
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route, S : InjectedScreen<*, *, *, *, *>> createCustomScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
): CustomScreenDeclaration<R, Unit, S> {
    return CustomScreenDeclaration(
        presentation,
        transitions,
        paramsFunction = { _ -> },
    )
}

/**
 * Объявляет экран со своим классом, который при открытии получает данные [P].
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Поэтому результат должен
 * зависеть только от маршрута. Данные получают через `@Inject` и класс экрана, и его части.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val foundItemEntry = createCustomScreenEntry<FoundItemRoute, FoundItemParams, FoundItemScreen>(
 *     paramsFunction = { route -> FoundItemParams(route.id) },
 * )
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param S класс экрана с `@Inject`, наследник [InjectedScreen]
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные экрана по маршруту
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route, P : Any, S : InjectedScreen<*, *, *, *, *>> createCustomScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    paramsFunction: (R) -> P,
): CustomScreenDeclaration<R, P, S> {
    return CustomScreenDeclaration(
        presentation,
        transitions,
        paramsFunction,
    )
}
