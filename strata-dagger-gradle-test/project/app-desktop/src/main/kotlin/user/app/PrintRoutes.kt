package user.app

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.navigation.screen.ScreenFactory

// Маршруты обоих стеков и маршрут контракта: их сравнивает тест.
@OptIn(StrataDaggerGeneratedApi::class)
internal fun printRoutes(routes: RoutesComponent) {
    val mainComponent = routes.getMainComponents()
        .create(StackLifecycle())
    val suggestComponent = routes.getSuggestComponents()
        .create(StackLifecycle())
    printScreens(prefix = "route", mainComponent.getScreens())
    printScreens(prefix = "suggest", suggestComponent.getScreens())
    val contractRoute = routes.getHistoryContract()
        .createRoute()
    println(message = "contract: $contractRoute")
}

private fun printScreens(prefix: String, screens: Set<ScreenFactory<*>>) {
    screens.map { factory -> factory.routeClass }
        .mapNotNull { routeClass -> routeClass.simpleName }
        .sorted()
        .forEach { route -> println(message = "$prefix: $route") }
}
