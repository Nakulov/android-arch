package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.dagger.fixture.SearchContainerView
import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.kotest.core.spec.style.BehaviorSpec

// Стеки — сам ContainerStacks: объявлению нужен только их тип.
class CreateContainerEntrySpec : BehaviorSpec({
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
