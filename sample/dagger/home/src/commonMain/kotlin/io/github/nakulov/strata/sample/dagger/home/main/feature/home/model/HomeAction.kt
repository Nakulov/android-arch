package io.github.nakulov.strata.sample.dagger.home.main.feature.home.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.navigation.Route

internal sealed interface HomeAction : Action {

    data class Select(
        val route: Route,
    ) : HomeAction,
        Wish
}
