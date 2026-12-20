package io.github.nakulov.strata.sample.session

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.session.login.LoginScreen
import io.github.nakulov.strata.sample.session.login.router.LoginRoute

/**
 * Экраны сессии для `Screens` приложения: вход открывается маршрутом [LoginRoute]. Панель с кнопкой «Войти»
 * показывает Activity приложения над стеком.
 */
fun createSessionScreens(): Set<ScreenFactory<*>> {
    return setOf(
        screen<LoginRoute> { _ ->
            val loginScreen = remember { LoginScreen() }
            loginScreen.Content()
        },
    )
}
