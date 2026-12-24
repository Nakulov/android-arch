package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

private const val WINDOW_TITLE = "Strata Dagger"

// Компонент — один на приложение, поэтому создаётся до окна.
fun main() {
    val component = DaggerAppComponent.create()
    application {
        Window(onCloseRequest = { exitApplication() }, title = WINDOW_TITLE) {
            ShopApp(component)
        }
    }
}
