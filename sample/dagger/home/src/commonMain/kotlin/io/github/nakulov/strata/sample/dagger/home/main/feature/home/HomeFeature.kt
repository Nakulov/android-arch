package io.github.nakulov.strata.sample.dagger.home.main.feature.home

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeState
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeNavigation
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeStacks
import javax.inject.Inject

internal class HomeFeature
@Inject constructor(
    actor: HomeActor,
    stacks: HomeStacks,
) : Feature<HomeAction, HomeState, HomeAction, HomeNavigation>(
    initialState = HomeState(sections = stacks.sections),
    actor = actor,
    reducer = { state, _ -> state },
    preProcessor = createReactions {
        on<HomeAction.Select> { select, _ -> out(HomeNavigation.SelectSection(route = select.route)) }
    },
)
