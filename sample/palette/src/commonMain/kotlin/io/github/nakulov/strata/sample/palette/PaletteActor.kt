package io.github.nakulov.strata.sample.palette

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class PaletteActor : Actor<PaletteAction, PaletteState, PaletteAction>() {

    init {
        passThrough<PaletteAction.OpenPicker>()
        passThrough<PaletteAction.Select>()
        passThrough<PaletteAction.Clear>()
    }

    private inline fun <reified A : PaletteAction> passThrough() {
        on<A>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
