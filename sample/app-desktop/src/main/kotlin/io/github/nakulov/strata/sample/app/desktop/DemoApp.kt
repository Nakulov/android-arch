package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.sample.app.desktop.navigation.DemoRoute
import io.github.nakulov.strata.sample.app.desktop.navigation.createDemoScreens

// Демо навигации: держатель у владельца окна, хост рисует его дерево.
@Composable
fun DemoApp() {
    val screens = remember { createDemoScreens() }
    val holder = rememberNavigationHolder(screens, DemoRoute.Home)
    StrataNavHost(holder)
}
