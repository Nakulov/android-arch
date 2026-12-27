package user.app

// Граф создаётся по-настоящему: оба стека собираются без ошибки о повторе маршрута.
fun main() {
    val component = DaggerAppComponent.create()
    val owner = AppOwner()
    component.getMainStack()
        .getOrCreate(owner)
    component.getSuggestStack()
        .getOrCreate(owner)
    printRoutes(DaggerRoutesComponent.create())
}
