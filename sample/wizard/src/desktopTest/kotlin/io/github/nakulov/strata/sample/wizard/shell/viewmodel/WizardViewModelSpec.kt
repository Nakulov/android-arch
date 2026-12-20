package io.github.nakulov.strata.sample.wizard.shell.viewmodel

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.WizardFeature
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRouter
import io.github.nakulov.strata.sample.wizard.shell.view.model.WizardViewState
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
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
    val router = WizardRouter(RecordingNavigator(), logger)
    val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)

    given(name = "шаг отметил") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature(steps)) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
            }
            then {
                snapshot.viewState shouldBe WizardViewState(marks = 1)
            }
        }
    }

    given(name = "убийство процесса после отметки") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { WizardViewModel(WizardFeature(steps)) },
            ) {
                create()
                viewModel.handle
                    .accept(WizardAction.Mark)
                saveAndRecreate()
            }
            then {
                snapshot.viewState shouldBe WizardViewState(marks = 1)
            }
        }
    }
})
