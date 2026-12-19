package io.github.nakulov.strata.sample.sheet.home.feature.home

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeAction
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState

// Пример без загрузки: Effect — само действие.
internal class SheetHomeActor : Actor<SheetHomeAction, SheetHomeState, SheetHomeAction>() {

    init {
        handle<SheetHomeAction.OpenSheet>(PassThroughHandler())
        handle<SheetHomeAction.ShowResult>(PassThroughHandler())
    }
}
