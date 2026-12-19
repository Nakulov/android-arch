package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState

// Пример без загрузки: Effect — само действие.
internal class TabsActor : Actor<TabsAction, TabsState, TabsAction>() {

    init {
        handle<TabsAction.Select>(PassThroughHandler())
    }
}
