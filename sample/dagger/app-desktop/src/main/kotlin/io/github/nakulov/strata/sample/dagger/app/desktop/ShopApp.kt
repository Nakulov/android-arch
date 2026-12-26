package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute

// Содержимое окна магазина. Каждый create() даёт новый стек, поэтому экраны окна помнит remember.
@Composable
internal fun ShopApp(component: AppComponent) {
    val screens = remember {
        component.getMainStack()
            .create()
            .screens
    }
    StrataNavHost(rememberNavigationHolder(screens, HomeRoute))
}
