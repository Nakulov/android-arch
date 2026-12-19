package io.github.nakulov.strata.sample.windows.main.feature.windows

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsAction
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import io.github.nakulov.strata.sample.windows.main.router.WindowsNavigation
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
class WindowsFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<WindowsNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = WindowsFeature()

    given(name = "текст изменён дважды") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WindowsAction.ChangeText(text = "Т"))
                    accept(WindowsAction.ChangeText(text = "Те"))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe WindowsState(text = "Те")
            }
        }
    }

    given(name = "открыты диалог, страница и новое окно") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(WindowsAction.ShowDialog)
                    advanceUntilIdle()
                    accept(WindowsAction.OpenPage)
                    advanceUntilIdle()
                    accept(WindowsAction.OpenWindow)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence {
                    newsConsumer(
                        listOf(
                            WindowsNavigation.OpenDialog,
                            WindowsNavigation.OpenPage(number = 1),
                            WindowsNavigation.OpenWindow(number = 1),
                        ),
                    )
                }
            }
        }
    }
})
