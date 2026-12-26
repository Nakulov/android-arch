package io.github.nakulov.strata.dagger.entry

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchView
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.dagger.graph.makeResultsHolder
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Показ — summaryEntry и lostEntry, как у пользователя: объявление → созданный модуль → компонент приложения.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class CreateNestedScreenEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val holder = makeResultsHolder(probe = mockk(relaxUnitFun = true), logger = mockk(relaxUnitFun = true))

    given(name = "экран открыт в своём контейнере") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
                waitForIdle()
                holder.execute(NavigationCommand.OnChild(NavigationCommand.Push(route = SearchRoute.Summary)))
                waitForIdle()
                then(name = "показывает данные из ViewModel контейнера") {
                    onNodeWithText(OVERVIEW_SUMMARY).assertIsDisplayed()
                }
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = LOST_MESSAGE,
        options = TestOptions(name = "экран открыт в чужом контейнере"),
    ) {
        runComposeUiTest {
            setContent { StrataNavHost(holder) }
            holder.execute(NavigationCommand.Push(route = SearchRoute.Overview))
            waitForIdle()
            holder.execute(NavigationCommand.OnChild(NavigationCommand.Push(route = SearchRoute.Lost)))
            waitForIdle()
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = NOT_IN_CONTAINER_MESSAGE,
        options = TestOptions(name = "экран открыт вне контейнера"),
    ) {
        runComposeUiTest {
            setContent { StrataNavHost(holder) }
            holder.execute(NavigationCommand.Push(route = SearchRoute.Summary))
            waitForIdle()
        }
    }
    given(name = "экран без настроек") {
        val entry =
            createNestedScreenEntry<SearchRoute.Results, SearchViewModel, SearchParams, SearchView, SearchViewModel>(
                paramsFunction = { route, _ -> SearchParams(query = route.query) },
            )
        shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
            entry.paramsFunction(SearchRoute.Results(query = QUERY), mockk())
        }
        shouldReturnTest(expected = FullScreenPresentation, options = TestOptions(name = "показ на всё окно")) {
            entry.presentation
        }
        shouldReturnTest(expected = null, options = TestOptions(name = "переход хоста")) {
            entry.transitions
        }
    }
    given(name = "экран со своими показом и переходом") {
        val entry =
            createNestedScreenEntry<SearchRoute.Results, SearchViewModel, SearchParams, SearchView, SearchViewModel>(
                presentation = DialogPresentation(),
                transitions = StrataTransitions.default,
                paramsFunction = { route, _ -> SearchParams(query = route.query) },
            )
        shouldReturnTest(expected = DialogPresentation(), options = TestOptions(name = "показ")) {
            entry.presentation
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
})
