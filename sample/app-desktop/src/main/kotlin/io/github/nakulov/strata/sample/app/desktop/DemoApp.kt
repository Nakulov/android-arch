package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.app.desktop.navigation.DemoRoute

// Демо навигации в главном окне: держатель у владельца окна, хост рисует его дерево. Экраны — общие для всех окон
// приложения. Обработчика на корне нет: Esc на корне главного окна ничего не делает.
@Composable
fun DemoApp(screens: Screens) {
    val holder = rememberNavigationHolder(screens, DemoRoute.Home)
    StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()))
}
