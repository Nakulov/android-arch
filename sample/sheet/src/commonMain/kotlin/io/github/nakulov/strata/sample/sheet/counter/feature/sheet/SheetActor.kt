package io.github.nakulov.strata.sample.sheet.counter.feature.sheet

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetAction
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetState

// Пример без загрузки: Effect — само действие.
internal class SheetActor : Actor<SheetAction, SheetState, SheetAction>() {

    init {
        handle<SheetAction.Increment>(PassThroughHandler())
        handle<SheetAction.Finish>(PassThroughHandler())
    }
}
