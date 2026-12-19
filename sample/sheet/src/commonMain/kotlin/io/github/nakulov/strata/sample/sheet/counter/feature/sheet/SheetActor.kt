package io.github.nakulov.strata.sample.sheet.counter.feature.sheet

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetAction
import io.github.nakulov.strata.sample.sheet.counter.feature.sheet.model.SheetState
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class SheetActor : Actor<SheetAction, SheetState, SheetAction>() {

    init {
        passThrough<SheetAction.Increment>()
        passThrough<SheetAction.Finish>()
    }

    private inline fun <reified A : SheetAction> passThrough() {
        on<A>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
