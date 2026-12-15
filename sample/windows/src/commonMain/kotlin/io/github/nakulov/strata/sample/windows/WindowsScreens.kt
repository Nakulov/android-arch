package io.github.nakulov.strata.sample.windows

import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen

/**
 * Экраны примера «окна» для `Screens` приложения: пример открывается маршрутом [WindowsRoute.Home]. Новое окно
 * открывает [opener] приложения; страницы пишут очистку своих ViewModel в [logger].
 */
fun createWindowsScreens(opener: WindowOpener, logger: StrataNavigationLogger): Set<ScreenFactory<*>> {
    return setOf(
        screen<WindowsRoute.Home> { _ -> WindowsHome(opener) },
        screen<WindowsRoute.Page> { route -> WindowsPage(route, logger) },
    )
}
