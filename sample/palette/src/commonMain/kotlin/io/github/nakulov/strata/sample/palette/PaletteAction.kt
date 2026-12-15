package io.github.nakulov.strata.sample.palette

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PaletteAction : Action {

    data object OpenPicker : PaletteAction, Wish

    data class Select(
        val color: String,
    ) : PaletteAction,
        Wish

    data object Clear : PaletteAction, Wish
}
