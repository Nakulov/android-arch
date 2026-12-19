package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.windows.dialog.router.DialogRoute
import io.github.nakulov.strata.sample.windows.page.router.PageRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class WindowsRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val opener = mockk<WindowOpener>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = WindowsRouter(
        navigator,
        opener,
        logger,
    )

    given(name = "открыт диалог") {
        `when` {
            router.onNavigation(WindowsNavigation.OpenDialog)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = DialogRoute))
                confirmVerified(opener)
            }
        }
    }

    given(name = "открыта страница") {
        `when` {
            router.onNavigation(WindowsNavigation.OpenPage(number = 1))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = PageRoute(number = 1)))
                confirmVerified(opener)
            }
        }
    }

    given(name = "открыто новое окно") {
        `when` {
            router.onNavigation(WindowsNavigation.OpenWindow(number = 1))
            then {
                verifySequence { opener.open(PageRoute(number = 1)) }
                navigator.commands shouldBe emptyList()
            }
        }
    }
})
