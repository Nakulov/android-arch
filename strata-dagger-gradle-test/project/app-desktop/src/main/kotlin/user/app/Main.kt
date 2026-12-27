package user.app

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.navigation.contract.createRoute

// Граф создаётся по-настоящему: набор экранов собирается без ошибки о повторе маршрута. Маршруты набора и маршрут
// контракта сравнивает тест.
@OptIn(StrataDaggerGeneratedApi::class)
fun main() {
    DaggerAppComponent.create()
        .getMainStack()
        .getOrCreate(AppOwner())
    val routes = DaggerRoutesComponent.create()
    routes.stackComponents()
        .create(StackLifecycle())
        .screens()
        .mapNotNull { factory -> factory.routeClass.simpleName }
        .sorted()
        .forEach { route -> println(message = "route: $route") }
    val contractRoute = routes.getHistoryContract()
        .createRoute()
    println(message = "contract: $contractRoute")
}
