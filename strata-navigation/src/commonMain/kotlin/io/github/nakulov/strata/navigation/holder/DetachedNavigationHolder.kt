package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Держатель без владельца — для тестов: команды, «назад», результат — как у рабочего, без сохранения дерева;
 * [logger] — мок в тесте.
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
