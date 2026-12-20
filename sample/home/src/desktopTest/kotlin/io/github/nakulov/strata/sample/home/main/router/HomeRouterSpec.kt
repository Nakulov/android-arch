package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.home.HomeTestRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class HomeRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    // Мок без заглушек: предупреждение Router роняет тест.
    val router = HomeRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "открыт пункт") {
        `when` {
            router.onNavigation(HomeNavigation.OpenRoute(route = HomeTestRoute(number = 1)))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = HomeTestRoute(number = 1)))
            }
        }
    }
})
