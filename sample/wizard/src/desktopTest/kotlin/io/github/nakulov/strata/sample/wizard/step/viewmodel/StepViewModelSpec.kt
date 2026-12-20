package io.github.nakulov.strata.sample.wizard.step.viewmodel

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.test.FakeFeatureHandle
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
import io.github.nakulov.strata.sample.wizard.step.view.model.StepViewState
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class StepViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val router = NoNavigationRouter(logger)
    val title = "Шаг"
    val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)
    val wizard = FakeFeatureHandle<WizardAction, WizardState>(initial = WizardState(steps = steps, marks = 2))

    withGivens(
        nameFn = { case -> "открыт шаг ${case.arg1}, последний: ${case.arg2}" },
        case(arg1 = WizardStepRoute.First, arg2 = false),
        case(arg1 = WizardStepRoute.Second, arg2 = true),
    ) { route, isLast ->
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = {
                    StepViewModel(
                        route,
                        title,
                        wizard,
                    )
                },
            ) {
                create()
            }
            then {
                snapshot.viewState shouldBe StepViewState(
                    title = title,
                    marks = 2,
                    isLast = isLast,
                )
            }
        }
    }

    given(name = "отметка") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = {
                    StepViewModel(
                        WizardStepRoute.First,
                        title,
                        wizard,
                    )
                },
            ) {
                create()
                viewModel.actions
                    .mark()
            }
            then {
                wizard.wishes shouldBe listOf(WizardAction.Mark)
            }
        }
    }

    given(name = "«далее»") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = {
                    StepViewModel(
                        WizardStepRoute.First,
                        title,
                        wizard,
                    )
                },
            ) {
                create()
                viewModel.actions
                    .goNext()
            }
            then {
                wizard.wishes shouldBe listOf(WizardAction.Next(from = WizardStepRoute.First))
            }
        }
    }
})
