package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.stack.rememberStack
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute

// Содержимое окна магазина. Стек хранит окно: у каждого окна он свой.
@Composable
internal fun ShopApp(component: AppComponent) {
    val stack = rememberStack(component.getMainStack())
    StrataNavHost(rememberNavigationHolder(stack.screens, HomeRoute))
}
