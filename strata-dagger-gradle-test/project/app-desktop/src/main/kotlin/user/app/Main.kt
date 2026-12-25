package user.app

import io.github.nakulov.strata.navigation.contract.createRoute

// Граф создаётся по-настоящему: набор экранов собирается без ошибки о повторе маршрута. Маршруты набора и маршрут
// контракта сравнивает тест.
fun main() {
    DaggerAppComponent.create()
        .getMainStack()
        .create()
        .screens
    val routes = DaggerRoutesComponent.create()
    routes.stackComponents()
        .create()
        .screens()
        .mapNotNull { factory -> factory.routeClass.simpleName }
        .sorted()
        .forEach { route -> println(message = "route: $route") }
    val contractRoute = routes.getHistoryContract()
        .createRoute()
    println(message = "contract: $contractRoute")
}
