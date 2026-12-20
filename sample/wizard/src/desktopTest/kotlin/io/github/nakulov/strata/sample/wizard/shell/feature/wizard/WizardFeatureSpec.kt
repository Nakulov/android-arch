package io.github.nakulov.strata.sample.wizard.shell.feature.wizard

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.shell.router.WizardNavigation
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class WizardFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<WizardNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)
    val feature = WizardFeature(steps)

    given(name = "шаг отметил") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Mark)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe WizardState(steps = steps, marks = 1)
            }
        }
    }

    given(name = "шаг открыл следующий") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Open(step = WizardStepRoute.Second))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.OpenStep(step = WizardStepRoute.Second))) }
                feature.state
                    .value shouldBe WizardState(steps = steps, marks = 0)
            }
        }
    }

    given(name = "мастер завершён без отметок") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Finish)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.Finished(marks = 0))) }
            }
        }
    }

    given(name = "«далее» от первого шага") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Next(from = WizardStepRoute.First))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.OpenStep(step = WizardStepRoute.Second))) }
                feature.state
                    .value shouldBe WizardState(steps = steps, marks = 0)
            }
        }
    }

    given(name = "отметка и «далее» от последнего шага") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Mark)
                    accept(WizardAction.Next(from = WizardStepRoute.Second))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.Finished(marks = 1))) }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = "Шага нет в мастере: Third") {
        runTest {
            feature.test(this) {
                accept(WizardAction.Next(from = WizardStepRoute.Third))
                advanceUntilIdle()
            }
        }
    }
})
