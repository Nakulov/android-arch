package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens

/**
 * Держатель для теста навигации без Activity и окна: команды, «назад», результат — как у рабочего; дерево не
 * сохраняется. Для `StrataNavHost` в UI-тесте и проверки переходов.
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
