package io.github.nakulov.strata.sample.picker.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.picker.main.feature.picker.PickerFeature
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.router.PickerRouter
import io.github.nakulov.strata.sample.picker.main.view.PickerActions
import io.github.nakulov.strata.sample.picker.main.view.model.PickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class PickerViewModel(
    private val feature: PickerFeature,
) : StrataViewModel<PickerViewState, NoEvents, PickerActions, PickerRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PickerActions {

    override val viewState: StateFlow<PickerViewState> = viewStateOf(feature) { state ->
        PickerViewState(colors = state.colors, selected = state.selected)
    }

    override val actions: PickerActions
        get() = this

    override fun pick(color: String) {
        feature.accept(PickerAction.Pick(color = color))
    }

    override fun clear() {
        feature.accept(PickerAction.Clear)
    }
}
