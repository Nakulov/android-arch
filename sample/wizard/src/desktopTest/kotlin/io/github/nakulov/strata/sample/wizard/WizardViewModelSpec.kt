package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class WizardViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = WizardRouter(navigator, logger)

    given(name = "шаг отметил и открыл следующий") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature()) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
                viewModel.handle
                    .accept(WizardAction.Open(step = WizardRoute.Second))
            }
            then {
                snapshot.viewState shouldBe WizardState(marks = 1)
                navigator.commands shouldBe listOf(
                    NavigationCommand.OnChild(command = NavigationCommand.Push(route = WizardRoute.Second)),
                )
            }
        }
    }

    given(name = "шаг отметил и завершил мастер") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature()) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
                viewModel.handle
                    .accept(WizardAction.Finish)
            }
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = WizardResult(marks = 1)))
            }
        }
    }

    given(name = "убийство процесса после отметки") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature()) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
                saveAndRecreate()
            }
            then {
                snapshot.viewState shouldBe WizardState(marks = 1)
            }
        }
    }
})
