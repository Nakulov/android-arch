package io.github.nakulov.strata.sample.windows

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.windows.dialog.DialogScreen
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRoute
import io.github.nakulov.strata.sample.windows.main.WindowsScreen
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRoute
import io.github.nakulov.strata.sample.windows.page.PageScreen
import io.github.nakulov.strata.sample.windows.page.router.PageRoute

/**
 * Экраны примера «окна» для `Screens` приложения: пример открывается маршрутом [WindowsRoute]. Новое окно открывает
 * [opener] приложения; страницы пишут очистку своих ViewModel в [logger].
 */
fun createWindowsScreens(opener: WindowOpener, logger: StrataNavigationLogger): Set<ScreenFactory<*>> {
    return setOf(
        screen<WindowsRoute> { _ ->
            val windowsScreen = remember { WindowsScreen(opener) }
            windowsScreen.Content()
        },
        screen<PageRoute> { route ->
            val pageScreen = remember { PageScreen(route, logger) }
            pageScreen.Content()
        },
        screen<DialogRoute>(presentation = DialogPresentation()) { _ ->
            val dialogScreen = remember { DialogScreen() }
            dialogScreen.Content()
        },
    )
}
