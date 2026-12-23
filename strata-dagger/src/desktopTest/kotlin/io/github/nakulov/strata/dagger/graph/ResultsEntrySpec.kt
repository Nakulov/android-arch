package io.github.nakulov.strata.dagger.graph

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.SearchRoute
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

// Экран целиком, как у пользователя: объявление → созданный модуль → компонент приложения → показ.
// Отступление от KT-TEST-1 согласовано в плане: проверяется связка двух модулей, одного файла кода у неё нет.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ResultsEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val holder = makeResultsHolder(probe, logger = mockk(relaxUnitFun = true))

    given(name = "экран открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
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
                holder.execute(NavigationCommand.Push(route = makeResultsRoute()))
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                waitForIdle()
                holder.back()
                waitForIdle()
            }
            then {
                // Общий объект и ViewModel прежние, View и Router новые. Лишний Router в середине: ядро даёт экрану
                // новый навигатор, когда над ним открывается другой.
                verifySequence {
                    probe.onCreated(SESSION_PART)
                    probe.onCreated(VIEW_PART)
                    probe.onCreated(VIEW_MODEL_PART)
                    probe.onCreated(ROUTER_PART)
                    probe.onCreated(ROUTER_PART)
                    probe.onCreated(VIEW_PART)
                    probe.onCreated(ROUTER_PART)
                }
            }
        }
    }
})
