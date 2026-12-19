package io.github.nakulov.strata.navigation.contract

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute

/**
 * Открывает экран другого модуля, который возвращает результат.
 *
 * ### Как работает
 * Маршрут из контракта объявляет тип результата. Маршрут с другим результатом не компилируется.
 *
 * ### Пример
 * ```
 * fun interface FilterContract : ResultScreenContract<FilterInput, FilterResult>
 * ```
 *
 * @param I вход экрана; экран без входа — `Unit`
 * @param O тип результата
 */
public fun interface ResultScreenContract<I, O : NavigationResult> : ScreenContract<I> {

    override fun createRoute(input: I): ResultRoute<O>
}
