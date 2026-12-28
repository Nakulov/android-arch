package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.nakulov.strata.sample.dagger.app.desktop.window.OpenWindows
import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowContent
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute

private const val SHOP_TITLE = "Strata Dagger"
private const val PAYMENT_TITLE = "Strata Dagger — касса"
private const val WINDOW_MENU = "Окно"
private const val NEW_WINDOW = "Новое окно"
private const val PAYMENT = "Касса"

// Компонент — один на приложение, поэтому создаётся до окон. Закрыто последнее окно — приложение завершается само.
fun main() {
    val component = DaggerAppComponent.create()
    val openWindows = component.getOpenWindows()
    application {
        for ((id, content) in openWindows.windows) {
            key(id) {
                AppWindow(
                    id = id,
                    content = content,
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
    content: WindowContent,
    component: AppComponent,
    openWindows: OpenWindows,
) {
    val title = when (content) {
        is WindowContent.Shop -> SHOP_TITLE
        is WindowContent.Payment -> PAYMENT_TITLE
    }
    Window(onCloseRequest = { openWindows.close(id) }, title = title) {
        MenuBar {
            Menu(text = WINDOW_MENU) {
                Item(text = NEW_WINDOW, onClick = { openWindows.open(WindowContent.Shop) })
                Item(text = PAYMENT, onClick = { openWindows.open(WindowContent.Payment(startRoute = UnpaidRoute)) })
            }
        }
        when (content) {
            is WindowContent.Shop -> ShopApp(component)
            is WindowContent.Payment -> PaymentApp(component, content.startRoute)
        }
    }
}
