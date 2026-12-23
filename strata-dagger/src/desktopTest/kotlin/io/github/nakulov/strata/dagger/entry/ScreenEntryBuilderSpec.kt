package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchView
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.kotest.core.spec.style.BehaviorSpec

private const val QUERY = "kotlin"

class ScreenEntryBuilderSpec : BehaviorSpec({
    shouldReturnTest(expected = Unit, options = TestOptions(name = "экран без данных")) {
        screenEntry<SearchRoute.Home, SearchView, SearchViewModel>().params(SearchRoute.Home)
    }
    shouldReturnTest(expected = SearchParams(query = QUERY), options = TestOptions(name = "данные из маршрута")) {
        val entry = screenEntry<SearchRoute.Results, SearchParams, SearchView, SearchViewModel>(
            params = { route -> SearchParams(query = route.query) },
        )
        entry.params(SearchRoute.Results(query = QUERY))
    }
})
