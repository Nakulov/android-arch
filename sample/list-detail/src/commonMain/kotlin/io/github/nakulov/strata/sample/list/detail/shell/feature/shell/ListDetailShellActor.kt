package io.github.nakulov.strata.sample.list.detail.shell.feature.shell

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellState

// Пример без загрузки: Effect — само действие.
internal class ListDetailShellActor : Actor<ListDetailShellAction, ListDetailShellState, ListDetailShellAction>() {

    init {
        handle<ListDetailShellAction.Select>(PassThroughHandler())
    }
}
