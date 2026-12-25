package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.graph.SuggestionsScreen
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.style.BehaviorSpec

class CustomScreenEntryBuilderSpec : BehaviorSpec({
    shouldReturnTest(expected = Unit, options = TestOptions(name = "экран без данных")) {
        createCustomScreenEntry<SearchRoute.Home, SuggestionsScreen>().params(SearchRoute.Home)
    }
    shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
        val entry = createCustomScreenEntry<SearchRoute.Results, SearchParams, SuggestionsScreen>(
            params = { route -> SearchParams(query = route.query) },
        )
        entry.params(SearchRoute.Results(query = QUERY))
    }
    given(name = "экран без данных со своими показом и переходом") {
        val entry = createCustomScreenEntry<SearchRoute.Home, SuggestionsScreen>(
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
        val entry = createCustomScreenEntry<SearchRoute.Results, SearchParams, SuggestionsScreen>(
            presentation = DialogPresentation(),
            transitions = StrataTransitions.default,
            params = { route -> SearchParams(query = route.query) },
        )
        shouldReturnTest(expected = DialogPresentation(), options = TestOptions(name = "показ")) {
            entry.presentation
        }
        shouldReturnTest(expected = StrataTransitions.default, options = TestOptions(name = "переход")) {
            entry.transitions
        }
    }
})
