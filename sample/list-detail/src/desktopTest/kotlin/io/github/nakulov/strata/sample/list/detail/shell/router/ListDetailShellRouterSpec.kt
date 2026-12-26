package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ListDetailShellRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = ListDetailShellRouter(navigator, logger)

    given(name = "выбрана вкладка") {
        `when` {
            router.onNavigation(ListDetailShellNavigation.SelectTab(tab = ListDetailRoute))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.SelectStack(stack = ListDetailRoute))
            }
        }
    }
})
