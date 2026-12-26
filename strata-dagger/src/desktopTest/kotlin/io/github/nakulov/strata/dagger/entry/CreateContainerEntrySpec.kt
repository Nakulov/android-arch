package io.github.nakulov.strata.dagger.entry

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.fixture.SearchContainerView
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.github.nakulov.strata.dagger.graph.ROUTER_PART
import io.github.nakulov.strata.dagger.graph.SESSION_PART
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.dagger.graph.VIEW_PART
import io.github.nakulov.strata.dagger.graph.makeResultsHolder
import io.github.nakulov.strata.dagger.graph.makeResultsRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Значения объявления: стеки — сам ContainerStacks, нужен только их тип. Показ — overviewEntry, как у пользователя:
// объявление → созданный модуль → компонент приложения.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class CreateContainerEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val holder = makeResultsHolder(probe, logger = mockk(relaxUnitFun = true))

    given(name = "контейнер открыт, выбран стек из контракта") {
        val results = makeResultsRoute()
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
                waitForIdle()
                holder.execute(NavigationCommand.SelectStack(stack = results))
                waitForIdle()
                then(name = "под заголовком контейнера — экран этого стека") {
                    onNodeWithText(OVERVIEW_TITLE).assertIsDisplayed()
                    onNodeWithText(results.query).assertIsDisplayed()
                }
            }
        }
    }
    given(name = "контейнер снова в композиции: переход на другой экран и возврат") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = SearchRoute.Home))
                waitForIdle()
                holder.back()
                waitForIdle()
            }
            then {
                // Общий объект и ViewModel прежние, View и Router новые — как у экрана в ResultsEntrySpec.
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
    given(name = "контейнер без данных и настроек") {
        val entry = createContainerEntry<
            SearchRoute.Home,
            ContainerStacks<SearchRoute.Home>,
            SearchContainerView,
            SearchViewModel,
            >()
        shouldReturnTest(expected = Unit, options = TestOptions(name = "данных нет")) {
            entry.paramsFunction(SearchRoute.Home)
        }
        shouldReturnTest(expected = StackBack.ToStart, options = TestOptions(name = "«назад» — на первый стек")) {
            entry.stackBack
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "контейнер без данных со своими «назад» и переходом") {
        val entry = createContainerEntry<
            SearchRoute.Home,
            ContainerStacks<SearchRoute.Home>,
            SearchContainerView,
            SearchViewModel,
            >(stackBack = StackBack.Close, transitions = StrataTransitions.default)
        shouldReturnTest(expected = StackBack.Close, options = TestOptions(name = "«назад»")) {
            entry.stackBack
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
    given(name = "контейнер с данными без настроек") {
        val entry = createContainerEntry<
            SearchRoute.Results,
            ContainerStacks<SearchRoute.Results>,
            SearchParams,
            SearchContainerView,
            SearchViewModel,
            >(paramsFunction = { route -> SearchParams(query = route.query) })
        shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
            entry.paramsFunction(SearchRoute.Results(query = QUERY))
        }
        shouldReturnTest(expected = StackBack.ToStart, options = TestOptions(name = "«назад» — на первый стек")) {
            entry.stackBack
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "контейнер с данными со своими «назад» и переходом") {
        val entry = createContainerEntry<
            SearchRoute.Results,
            ContainerStacks<SearchRoute.Results>,
            SearchParams,
            SearchContainerView,
            SearchViewModel,
            >(
            stackBack = StackBack.Close,
            transitions = StrataTransitions.default,
            paramsFunction = { route -> SearchParams(query = route.query) },
        )
        shouldReturnTest(expected = StackBack.Close, options = TestOptions(name = "«назад»")) {
            entry.stackBack
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
})
