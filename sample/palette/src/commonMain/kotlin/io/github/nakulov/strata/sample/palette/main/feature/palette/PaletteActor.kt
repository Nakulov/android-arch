package io.github.nakulov.strata.sample.palette.main.feature.palette

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteAction
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteState

// Пример без загрузки: Effect — само действие.
internal class PaletteActor : Actor<PaletteAction, PaletteState, PaletteAction>() {

    init {
        handle<PaletteAction.OpenPicker>(PassThroughHandler())
        handle<PaletteAction.Select>(PassThroughHandler())
        handle<PaletteAction.Clear>(PassThroughHandler())
    }
}
