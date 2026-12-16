package io.github.nakulov.strata.sample.sheet.screen

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.sheet.navigation.SheetNavigation
import io.github.nakulov.strata.sample.sheet.navigation.SheetResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class SheetRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = SheetRouter(navigator, logger)

    given(name = "счёт завершён") {
        `when` {
            router.onNavigation(SheetNavigation.Finished(count = 2))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = SheetResult(count = 2)))
            }
        }
    }
})
