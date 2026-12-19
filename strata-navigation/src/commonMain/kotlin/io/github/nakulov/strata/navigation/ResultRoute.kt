package io.github.nakulov.strata.navigation

/**
 * Маршрут экрана, который возвращает результат.
 *
 * ### Пример
 * ```
 * @Serializable
 * @SerialName("filter")
 * data object FilterRoute : ResultRoute<FilterResult>
 *
 * screen<FilterRoute, FilterResult> { _ -> FilterScreen() }
 * ```
 *
 * @param O тип результата; если результатов несколько — их общий `sealed`-родитель
 */
public interface ResultRoute<out O : NavigationResult> : Route
