package io.github.nakulov.strata.sample.sheet.screen

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.sheet.feature.SheetAction
import io.github.nakulov.strata.sample.sheet.feature.SheetFeature
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class SheetViewModel(
    private val feature: SheetFeature,
) : StrataViewModel<SheetViewState, NoEvents, SheetActions, SheetRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    SheetActions {

    override val viewState: StateFlow<SheetViewState> = viewStateOf(feature) { state ->
        SheetViewState(count = state.count)
    }

    override val actions: SheetActions
        get() = this

    override fun increment() {
        feature.accept(SheetAction.Increment)
    }

    override fun finish() {
        feature.accept(SheetAction.Finish)
    }
}
