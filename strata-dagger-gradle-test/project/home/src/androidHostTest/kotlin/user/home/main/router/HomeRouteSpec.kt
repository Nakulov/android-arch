package user.home.main.router

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.contract.ScreenContract
import io.github.nakulov.strata.navigation.contract.createRoute
import io.kotest.core.spec.style.BehaviorSpec

// Android-тест видит функции верхнего уровня из библиотек Android: иначе он не скомпилируется.
class HomeRouteSpec : BehaviorSpec({
    val contract = ScreenContract<Unit> { _ -> HomeRoute }

    shouldReturnTest(expected = HomeRoute, options = TestOptions(name = "функция верхнего уровня видна")) {
        contract.createRoute()
    }
})
