package io.github.nakulov.strata.sample.palette

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class PaletteViewModel(
    private val feature: PaletteFeature,
) : StrataViewModel<PaletteState, Nothing, PaletteActions, PaletteRouter>(
    features = listOf(feature),
    eventClass = Nothing::class,
),
    PaletteActions {

    override val viewState: StateFlow<PaletteState> = viewStateOf(feature) { state -> state }

    override val actions: PaletteActions
        get() = this

    override fun openPicker() {
        feature.accept(PaletteAction.OpenPicker)
    }

    override fun select(color: String) {
        feature.accept(PaletteAction.Select(color = color))
    }

    override fun clear() {
        feature.accept(PaletteAction.Clear)
    }
}
