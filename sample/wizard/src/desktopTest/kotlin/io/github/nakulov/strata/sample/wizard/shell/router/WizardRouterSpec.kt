package io.github.nakulov.strata.sample.wizard.shell.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.wizard.api.model.WizardResult
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class WizardRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = WizardRouter(navigator, logger)

    given(name = "шаг открыл следующий") {
        `when` {
            router.onNavigation(WizardNavigation.OpenStep(step = WizardStepRoute.Second))
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.OnChild(command = NavigationCommand.Push(route = WizardStepRoute.Second)),
                )
            }
        }
    }

    given(name = "мастер завершён с отметками") {
        `when` {
            router.onNavigation(WizardNavigation.Finished(marks = 1))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = WizardResult(marks = 1)))
            }
        }
    }
})
