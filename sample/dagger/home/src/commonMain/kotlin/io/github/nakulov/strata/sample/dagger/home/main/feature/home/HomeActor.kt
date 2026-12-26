package io.github.nakulov.strata.sample.dagger.home.main.feature.home

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.dagger.home.main.feature.home.model.HomeState
import javax.inject.Inject

// Загружать нечего: Effect — само действие.
internal class HomeActor
@Inject constructor() : Actor<HomeAction, HomeState, HomeAction>() {

    init {
        handle<HomeAction.Select>(PassThroughHandler())
    }
}
