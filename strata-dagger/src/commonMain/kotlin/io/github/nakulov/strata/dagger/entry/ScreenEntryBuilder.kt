package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.screen.view.StrataView
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel

/**
 * Объявляет экран, которому при открытии не нужны данные.
 *
 * ### Когда
 * Экран открывается одинаково при любом маршруте. Если данные нужны, есть вариант с `paramsFunction`.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param V View экрана, класс с `@Inject`
 * @param VM ViewModel экрана, класс с `@Inject`
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route, V : StrataView<*, *, *>, VM : StrataViewModel<*, *, *, *>> createScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
): ScreenDeclaration<R, Unit, V, VM> {
    return ScreenDeclaration(
        presentation,
        transitions,
        paramsFunction = { _ -> },
    )
}

/**
 * Объявляет экран, который при открытии получает данные [P].
 *
 * ### Когда
 * Экран показывает то, что указано в маршруте, например найденное с этим `id`. View, ViewModel и фичи получают [P]
 * через `@Inject`, а сам маршрут им не виден.
 *
 * ### Как работает
 * [paramsFunction] вызывается, когда экран открывается, и ещё раз — после убийства процесса. Поэтому результат должен
 * зависеть только от маршрута.
 *
 * ### Пример
 * ```
 * @ScreenEntry
 * internal val foundItemEntry = createScreenEntry<FoundItemRoute, FoundItemParams, FoundItemView, FoundItemViewModel>(
 *     paramsFunction = { route -> FoundItemParams(route.id) },
 * )
 * ```
 *
 * @param R маршрут экрана, класс с `@Serializable`
 * @param P данные экрана; свой класс, а не `String`: Dagger различает зависимости по типу
 * @param V View экрана, класс с `@Inject`
 * @param VM ViewModel экрана, класс с `@Inject`
 * @param presentation как показать экран; по умолчанию — на всё окно
 * @param transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` — переход
 * хоста
 * @param paramsFunction строит данные экрана по маршруту
 * @return объявление для [ScreenEntry]
 */
public fun <R : Route, P : Any, V : StrataView<*, *, *>, VM : StrataViewModel<*, *, *, *>> createScreenEntry(
    presentation: Presentation = FullScreenPresentation,
    transitions: StrataTransitions? = null,
    paramsFunction: (R) -> P,
): ScreenDeclaration<R, P, V, VM> {
    return ScreenDeclaration(
        presentation,
        transitions,
        paramsFunction,
    )
}
