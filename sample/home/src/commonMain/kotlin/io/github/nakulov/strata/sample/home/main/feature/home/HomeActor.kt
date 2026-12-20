package io.github.nakulov.strata.sample.home.main.feature.home

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeAction
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeState

// Экран без загрузки: Effect — само действие.
internal class HomeActor : Actor<HomeAction, HomeState, HomeAction>() {

    init {
        handle<HomeAction.OpenItem>(PassThroughHandler())
    }
}
