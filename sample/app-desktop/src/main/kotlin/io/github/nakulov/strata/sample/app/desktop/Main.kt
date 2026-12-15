package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.app.desktop.navigation.createDemoScreens

private const val APP_TITLE = "Strata"
private const val WINDOW_TITLE_PREFIX = "Strata — окно "

fun main() {
    application {
        val openWindows = remember { OpenWindows() }
        // Реализация обёртки лога — в точке входа: только здесь системный вызов, остальной код видит интерфейс.
        val screens = remember {
            createDemoScreens(openWindows, StrataNavigationLogger { message -> System.err.println(message) })
        }
        Window(onCloseRequest = { exitApplication() }, title = APP_TITLE) {
            // Каталог примеров — задача #11; пока окно показывает демо навигации.
            DemoApp(screens)
        }
        for ((id, start) in openWindows.windows) {
            key(id) {
                ExtraWindow(
                    id = id,
                    start = start,
                    screens = screens,
                    openWindows = openWindows,
                )
            }
        }
    }
}

// Esc на корне дополнительного окна закрывает его — решение приложения, не библиотеки.
@Composable
private fun ExtraWindow(
    id: Int,
    start: Route,
    screens: Screens,
    openWindows: OpenWindows,
) {
    Window(onCloseRequest = { openWindows.close(id) }, title = WINDOW_TITLE_PREFIX + id) {
        WindowContent(
            screens,
            start,
            rootBackAction = { openWindows.close(id) },
        )
    }
}
