package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Создаёт держатель навигации для теста, без Activity и окна.
 *
 * ### Когда
 * UI-тест рисует `StrataNavHost` или тест проверяет переходы между настоящими экранами.
 *
 * ### Как работает
 * Команды, «назад» и результаты работают как обычно. Стек нигде не сохраняется.
 *
 * ### Пример
 * ```
 * val holder = testNavigationHolder(screens, start = SearchRoute, logger = logger)
 * setContent { StrataNavHost(holder) }
 * ```
 *
 * @param screens экраны, которые нужны тесту
 * @param start маршрут первого экрана
 * @param logger куда держатель пишет предупреждения; обычно мок, по нему проверяют отклонённые команды
 * @return новый держатель с одним экраном [start]
 */
@OptIn(StrataNavigationTestApi::class)
public fun testNavigationHolder(
    screens: Screens,
    start: Route,
    logger: StrataNavigationLogger,
): NavigationHolder {
    return createDetachedNavigationHolder(
        screens,
        start,
        logger,
    )
}
