package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.fixture.createStackOwner
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.testNavigationHolder

const val QUERY = "kotlin"
const val SESSION_PART = "общий объект"
const val SCREEN_PART = "класс экрана"
const val VIEW_PART = "View"
const val VIEW_MODEL_PART = "ViewModel"
const val ROUTER_PART = "Router"

fun makeResultsHolder(probe: PartsProbe, logger: StrataNavigationLogger): NavigationHolder {
    val stack = makeAppComponent(probe).getMainStack()
        .getOrCreate(owner = createStackOwner())
    return testNavigationHolder(
        stack.screens,
        SearchRoute.Home,
        logger,
    )
}

fun makeAppComponent(probe: PartsProbe): ResultsAppComponent {
    return DaggerResultsAppComponent.factory()
        .create(probe)
}

fun makeResultsRoute(): SearchRoute.Results {
    return SearchRoute.Results(query = QUERY)
}
