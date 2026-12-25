package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchView
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.style.BehaviorSpec

class ScreenEntryBuilderSpec : BehaviorSpec({
    shouldReturnTest(expected = Unit, options = TestOptions(name = "экран без данных")) {
        createScreenEntry<SearchRoute.Home, SearchView, SearchViewModel>().paramsFunction(SearchRoute.Home)
    }
    shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
        val entry = createScreenEntry<SearchRoute.Results, SearchParams, SearchView, SearchViewModel>(
            paramsFunction = { route -> SearchParams(query = route.query) },
        )
        entry.paramsFunction(SearchRoute.Results(query = QUERY))
    }
    given(name = "экран без данных со своими показом и переходом") {
        val entry = createScreenEntry<SearchRoute.Home, SearchView, SearchViewModel>(
            presentation = DialogPresentation(),
            transitions = StrataTransitions.default,
        )
        shouldReturnTest(expected = DialogPresentation(), options = TestOptions(name = "показ")) {
            entry.presentation
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
    given(name = "экран с данными со своими показом и переходом") {
        val entry = createScreenEntry<SearchRoute.Results, SearchParams, SearchView, SearchViewModel>(
            presentation = DialogPresentation(),
            transitions = StrataTransitions.default,
            paramsFunction = { route -> SearchParams(query = route.query) },
        )
        shouldReturnTest(expected = DialogPresentation(), options = TestOptions(name = "показ")) {
            entry.presentation
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
})
