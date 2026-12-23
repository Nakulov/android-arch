package io.github.nakulov.strata.dagger.scope

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class RememberInjectedScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val componentSupplier = mockk<() -> String> {
        every { this@mockk.invoke() } returns RESULTS_COMPONENT
    }
    val screenFunction = mockk<(String) -> String> {
        every { this@mockk.invoke(RESULTS_COMPONENT) } returns RESULTS_TEXT
    }
    // Compose сравнивает лямбды через equals, это не создание экрана.
    excludeRecords {
        componentSupplier.equals(any())
        screenFunction.equals(any())
    }
    val holder = makeSearchHolder(
        componentSupplier,
        screenFunction,
        logger = mockk(relaxUnitFun = true),
    )

    given(name = "экран снова в композиции: переход на другой экран и возврат") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                waitForIdle()
                holder.back()
                waitForIdle()
            }
            then {
                // Экран новый, компонент прежний.
                verifySequence {
                    componentSupplier()
                    screenFunction(RESULTS_COMPONENT)
                    screenFunction(RESULTS_COMPONENT)
                }
            }
        }
    }
    given(name = "экран закрыт и открыт заново") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                waitForIdle()
                holder.back()
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                waitForIdle()
            }
            then {
                verifySequence {
                    componentSupplier()
                    screenFunction(RESULTS_COMPONENT)
                    componentSupplier()
                    screenFunction(RESULTS_COMPONENT)
                }
            }
        }
    }
    given(name = "две записи одного маршрута") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                waitForIdle()
            }
            then {
                verifySequence {
                    componentSupplier()
                    screenFunction(RESULTS_COMPONENT)
                    componentSupplier()
                    screenFunction(RESULTS_COMPONENT)
                }
            }
        }
    }
})
