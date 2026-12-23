package user.app

// Граф создаётся по-настоящему: набор экранов собирается без ошибки о повторе маршрута.
fun main() {
    DaggerAppComponent.create()
        .mainStack()
        .create()
        .screens
    println(message = "Стек создан")
}
