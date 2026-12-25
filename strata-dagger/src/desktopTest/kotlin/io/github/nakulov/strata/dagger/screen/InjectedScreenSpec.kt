package io.github.nakulov.strata.dagger.screen

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.QUERY
import io.github.nakulov.strata.dagger.graph.ROUTER_PART
import io.github.nakulov.strata.dagger.graph.SCREEN_PART
import io.github.nakulov.strata.dagger.graph.SESSION_PART
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.dagger.graph.VIEW_PART
import io.github.nakulov.strata.dagger.graph.makeResultsHolder
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Экран со своим классом: до InjectedScreen у него два базовых класса, зависимость получает из Dagger.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class InjectedScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val holder = makeResultsHolder(probe, logger = mockk(relaxUnitFun = true))

    given(name = "экран открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = SearchRoute.Suggestions(query = QUERY)))
                waitForIdle()
                then(name = "показывает данные из маршрута") {
                    onNodeWithText(QUERY).assertIsDisplayed()
                }
            }
        }
    }
    given(name = "экран снова в композиции: переход на другой экран и возврат") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = SearchRoute.Suggestions(query = QUERY)))
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                waitForIdle()
                holder.back()
                waitForIdle()
            }
            then {
                // Класс экрана, View и Router новые, общий объект и ViewModel прежние. Лишний Router в середине: ядро
                // даёт экрану новый навигатор, когда над ним открывается другой.
                verifySequence {
                    probe.onCreated(SESSION_PART)
                    probe.onCreated(VIEW_PART)
                    probe.onCreated(SCREEN_PART)
                    probe.onCreated(VIEW_MODEL_PART)
                    probe.onCreated(ROUTER_PART)
                    probe.onCreated(ROUTER_PART)
                    probe.onCreated(VIEW_PART)
                    probe.onCreated(SCREEN_PART)
                    probe.onCreated(ROUTER_PART)
                }
            }
        }
    }
})
