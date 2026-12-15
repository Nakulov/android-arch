package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens

// Исключение KT-TEST-6: окно в тесте. Держатель и хост — у своего владельца, как у окна CMP; закрытое окно
// (isOpen = false) уходит из композиции, как закрытый Window.
@Composable
fun TestWindow(
    owner: ViewModelStoreOwner,
    screens: Screens,
    logger: StrataNavigationLogger,
    isOpen: Boolean,
) {
    if (!isOpen) return
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        val holder = rememberNavigationHolder(
            screens,
            TestRoute.Home,
            logger,
        )
        StrataNavHost(holder)
    }
}
