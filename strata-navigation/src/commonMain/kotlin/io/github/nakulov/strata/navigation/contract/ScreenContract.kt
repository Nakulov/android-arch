package io.github.nakulov.strata.navigation.contract

import io.github.nakulov.strata.navigation.Route

/**
 * Открывает экран другого модуля, не показывая вызывающему его маршрут.
 *
 * ### Когда
 * Модули экранов не зависят друг от друга. Контракт и его вход лежат в отдельном api-модуле, а маршрут и реализация
 * контракта — в модуле экрана.
 *
 * ### Пример
 * ```
 * // api-модуль фильтра
 * fun interface FilterContract : ScreenContract<FilterInput>
 *
 * // модуль фильтра: FilterRoute — internal
 * fun createFilterContract(): FilterContract = FilterContract { input -> FilterRoute(input.category) }
 *
 * // модуль поиска получает контракт параметром
 * navigator.execute(NavigationCommand.Push(route = filter.createRoute(FilterInput(category))))
 * ```
 *
 * @param I вход экрана; экран без входа — `Unit`
 */
public fun interface ScreenContract<I> {

    /**
     * Создаёт маршрут экрана.
     *
     * @param input с чем открыть экран
     * @return маршрут для команды навигации
     */
    public fun createRoute(input: I): Route
}

/**
 * Создаёт маршрут экрана без входа: `history.createRoute()`.
 *
 * @return маршрут для команды навигации
 */
public fun ScreenContract<Unit>.createRoute(): Route {
    return createRoute(Unit)
}
