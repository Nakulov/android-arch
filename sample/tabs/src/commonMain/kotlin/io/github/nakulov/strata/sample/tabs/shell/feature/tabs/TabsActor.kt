package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class TabsActor : Actor<TabsAction, TabsState, TabsAction>() {

    init {
        on<TabsAction.Select>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
    }
}
