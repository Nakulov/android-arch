package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.nakulov.strata.sample.dagger.app.desktop.window.OpenWindows
import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowKind

private const val SHOP_TITLE = "Strata Dagger"
private const val PAYMENT_TITLE = "Strata Dagger — касса"
private const val WINDOW_MENU = "Окно"
private const val NEW_WINDOW = "Новое окно"
private const val PAYMENT = "Касса"

// Компонент — один на приложение, поэтому создаётся до окон. Закрыто последнее окно — приложение завершается само.
fun main() {
    val component = DaggerAppComponent.create()
    application {
        val openWindows = remember { OpenWindows() }
        for ((id, kind) in openWindows.windows) {
            key(id) {
                AppWindow(
                    id = id,
                    kind = kind,
                    component = component,
                    openWindows = openWindows,
                )
            }
        }
    }
}

@Composable
private fun AppWindow(
    id: Int,
    kind: WindowKind,
    component: AppComponent,
    openWindows: OpenWindows,
) {
    val title = when (kind) {
        WindowKind.SHOP -> SHOP_TITLE
        WindowKind.PAYMENT -> PAYMENT_TITLE
    }
    Window(onCloseRequest = { openWindows.close(id) }, title = title) {
        MenuBar {
            Menu(text = WINDOW_MENU) {
                Item(text = NEW_WINDOW, onClick = { openWindows.open(WindowKind.SHOP) })
                Item(text = PAYMENT, onClick = { openWindows.open(WindowKind.PAYMENT) })
            }
        }
        when (kind) {
            WindowKind.SHOP -> ShopApp(component)
            WindowKind.PAYMENT -> PaymentApp(component)
        }
    }
}
