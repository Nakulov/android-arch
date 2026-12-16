package io.github.nakulov.strata.sample.sheet.screen

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.sheet.feature.SheetAction
import io.github.nakulov.strata.sample.sheet.feature.SheetFeature
import io.github.nakulov.strata.sample.sheet.feature.SheetState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class SheetViewModel(
    private val feature: SheetFeature,
) : StrataViewModel<SheetState, Nothing, SheetActions, SheetRouter>(
    features = listOf(feature),
    eventClass = Nothing::class,
),
    SheetActions {

    override val viewState: StateFlow<SheetState> = viewStateOf(feature) { state -> state }

    override val actions: SheetActions
        get() = this

    override fun increment() {
        feature.accept(SheetAction.Increment)
    }

    override fun finish() {
        feature.accept(SheetAction.Finish)
    }
}
