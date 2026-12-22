package io.github.nakulov.strata.sample.palette.main.feature.palette

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteAction
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteState
import io.github.nakulov.strata.sample.palette.main.router.PaletteNavigation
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
class PaletteFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<PaletteNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = PaletteFeature()

    given(name = "выбран цвет") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PaletteAction.Select(color = GREEN_COLOR))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe PaletteState(color = GREEN_COLOR)
            }
        }
    }

    given(name = "выбранный цвет сброшен") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PaletteAction.Select(color = GREEN_COLOR))
                    accept(PaletteAction.Clear)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe PaletteState(color = null)
            }
        }
    }

    given(name = "выбор открыт с текущим цветом") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PaletteAction.Select(color = GREEN_COLOR))
                    accept(PaletteAction.OpenPicker)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(PaletteNavigation.OpenPicker(selected = GREEN_COLOR))) }
                feature.state
                    .value shouldBe PaletteState(color = GREEN_COLOR)
            }
        }
    }

    given(name = "выбор открыт без цвета") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(PaletteAction.OpenPicker)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(PaletteNavigation.OpenPicker(selected = null))) }
                feature.state
                    .value shouldBe PaletteState(color = null)
            }
        }
    }
})
