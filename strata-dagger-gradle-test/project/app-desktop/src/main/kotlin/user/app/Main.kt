package user.app

// Граф создаётся по-настоящему: набор экранов собирается без ошибки о повторе маршрута. Маршруты набора сравнивает тест.
fun main() {
    DaggerAppComponent.create()
        .getMainStack()
        .create()
        .screens
    DaggerRoutesComponent.create()
        .stackComponents()
        .create()
        .screens()
        .mapNotNull { factory -> factory.routeClass.simpleName }
        .sorted()
        .forEach { route -> println(message = "route: $route") }
}
