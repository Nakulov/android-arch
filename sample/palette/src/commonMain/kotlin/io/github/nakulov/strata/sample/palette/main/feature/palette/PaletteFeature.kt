package io.github.nakulov.strata.sample.palette.main.feature.palette

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteAction
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteState
import io.github.nakulov.strata.sample.palette.main.router.PaletteNavigation

// Фича палитры: выбранный цвет; открытие выбора — News в Router с текущим цветом.
internal class PaletteFeature :
    Feature<PaletteAction, PaletteState, PaletteAction, PaletteNavigation>(
        initialState = PaletteState(),
        actor = PaletteActor(),
        reducer = { state, effect ->
            when (effect) {
                is PaletteAction.Select -> state.copy(color = effect.color)
                is PaletteAction.Clear -> state.copy(color = null)
                is PaletteAction.OpenPicker -> state
            }
        },
        postProcessor = { state, effect ->
            when (effect) {
                is PaletteAction.OpenPicker -> listOf(
                    Reaction.Out(news = PaletteNavigation.OpenPicker(selected = state.color)),
                )

                is PaletteAction.Select,
                is PaletteAction.Clear,
                -> emptyList()
            }
        },
    )
