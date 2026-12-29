package user.app

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.ScreenContract
import io.github.nakulov.strata.navigation.contract.createRoute

// createRoute() — функция верхнего уровня из библиотеки Android: приложение должно её видеть.
internal fun createStartRoute(contract: ScreenContract<Unit>): Route {
    return contract.createRoute()
}
