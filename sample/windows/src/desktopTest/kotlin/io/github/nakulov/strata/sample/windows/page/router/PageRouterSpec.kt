package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class PageRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = PageRouter(navigator, logger)

    given(name = "открыта страница") {
        `when` {
            router.onNavigation(PageNavigation.OpenPage(number = 3))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = PageRoute(number = 3)))
            }
        }
    }
})
