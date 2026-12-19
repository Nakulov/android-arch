package io.github.nakulov.strata.sample.palette.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.palette.main.feature.palette.PaletteFeature
import io.github.nakulov.strata.sample.palette.main.feature.palette.model.PaletteAction
import io.github.nakulov.strata.sample.palette.main.router.PaletteRouter
import io.github.nakulov.strata.sample.palette.main.view.PaletteActions
import io.github.nakulov.strata.sample.palette.main.view.model.PaletteViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class PaletteViewModel(
    private val feature: PaletteFeature,
) : StrataViewModel<PaletteViewState, NoEvents, PaletteActions, PaletteRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PaletteActions {

    override val viewState: StateFlow<PaletteViewState> = viewStateOf(feature) { state ->
        PaletteViewState(color = state.color)
    }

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
