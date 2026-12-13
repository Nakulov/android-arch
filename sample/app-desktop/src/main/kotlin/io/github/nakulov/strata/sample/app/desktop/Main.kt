package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

private const val APP_TITLE = "Strata"

fun main() {
    application {
        Window(onCloseRequest = { exitApplication() }, title = APP_TITLE) {
            // Каталог примеров — задача #11; пока окно показывает демо навигации.
            DemoApp()
        }
    }
}
