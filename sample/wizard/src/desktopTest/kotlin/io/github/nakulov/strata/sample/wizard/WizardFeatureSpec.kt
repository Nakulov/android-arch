package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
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
    val feature = WizardFeature()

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
                    .value shouldBe WizardState(marks = 1)
            }
        }
    }

    given(name = "шаг открыл следующий") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Open(step = WizardRoute.Second))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.OpenStep(step = WizardRoute.Second))) }
                feature.state
                    .value shouldBe WizardState(marks = 0)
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

    given(name = "шаг отметил и завершил мастер") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WizardAction.Mark)
                    accept(WizardAction.Finish)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(WizardNavigation.Finished(marks = 1))) }
            }
        }
    }
})
