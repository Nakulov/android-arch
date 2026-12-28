package user.app

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.ScreenContract
import io.github.nakulov.strata.navigation.contract.createRoute
import user.home.main.router.HomeRoute

// createRoute() — функция верхнего уровня из библиотеки Android: приложение должно её видеть.
internal fun createStartRoute(): Route {
    val contract = ScreenContract<Unit> { _ -> HomeRoute }
    return contract.createRoute()
}
