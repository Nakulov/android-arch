package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Создаёт держатель навигации без Activity и окна. Только для тестов: команды, «назад» и результаты работают как
 * обычно, но стек нигде не сохраняется.
 *
 * @param screens экраны приложения
 * @param start маршрут первого экрана
 * @param logger куда держатель пишет предупреждения; в тесте — мок
 * @return новый держатель с одним экраном [start]
 */
@StrataNavigationTestApi
public fun createDetachedNavigationHolder(
    screens: Screens,
    start: Route,
    logger: StrataNavigationLogger,
): NavigationHolder {
    return createNavigationHolder(
        screens = screens,
        start = start,
        savedText = null,
        logger = logger,
    )
}
