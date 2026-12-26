package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchView
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.FullScreenPresentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

class CreateNestedScreenEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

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
