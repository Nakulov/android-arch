package io.github.nakulov.strata.dagger.graph

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.testNavigationHolder

const val QUERY = "kotlin"
const val SESSION_PART = "общий объект"
const val VIEW_PART = "View"
const val VIEW_MODEL_PART = "ViewModel"
const val ROUTER_PART = "Router"

fun makeResultsHolder(probe: PartsProbe, logger: StrataNavigationLogger): NavigationHolder {
    val home = screen<SearchRoute.Home> { _ -> BasicText(text = "Поиск") }
    val injected = DaggerResultsAppComponent.factory()
        .create(probe)
        .screens()
    return testNavigationHolder(
        Screens(injected + home),
        SearchRoute.Home,
        logger,
    )
}

fun makeResultsRoute(): SearchRoute.Results {
    return SearchRoute.Results(query = QUERY)
}
