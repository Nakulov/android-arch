package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.fixture.SearchRoute
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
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
    val stack = makeMainStack(probe).create()
    return testNavigationHolder(
        stack.screens,
        SearchRoute.Home,
        logger,
    )
}

fun makeMainStack(probe: PartsProbe): StackFactory<MainStack> {
    return DaggerResultsAppComponent.factory()
        .create(probe)
        .getMainStack()
}

fun makeResultsRoute(): SearchRoute.Results {
    return SearchRoute.Results(query = QUERY)
}
