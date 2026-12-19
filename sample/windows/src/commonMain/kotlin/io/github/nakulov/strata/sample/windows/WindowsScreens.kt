package io.github.nakulov.strata.sample.windows

import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRoute
import io.github.nakulov.strata.sample.windows.page.router.PageRoute

/**
 * Экраны примера «окна» для `Screens` приложения: пример открывается маршрутом [WindowsRoute]. Новое окно открывает
 * [opener] приложения; страницы пишут очистку своих ViewModel в [logger].
 */
fun createWindowsScreens(opener: WindowOpener, logger: StrataNavigationLogger): Set<ScreenFactory<*>> {
    return setOf(
        screen<WindowsRoute> { _ -> WindowsHome(opener) },
        screen<PageRoute> { route -> WindowsPage(route, logger) },
    )
}
