package io.github.nakulov.strata.sample.counter.picker.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.counter.picker.feature.picker.CounterPickerFeature
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRouter
import io.github.nakulov.strata.sample.counter.picker.view.CounterPickerActions
import io.github.nakulov.strata.sample.counter.picker.view.model.CounterPickerViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class CounterPickerViewModel(
    private val feature: CounterPickerFeature,
) : StrataViewModel<CounterPickerViewState, NoEvents, CounterPickerActions, CounterPickerRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    CounterPickerActions {

    override val viewState: StateFlow<CounterPickerViewState> = viewStateOf(feature) { state ->
        CounterPickerViewState(id = state.id)
    }

    override val actions: CounterPickerActions
        get() = this

    override fun pick() {
        feature.accept(CounterPickerAction.Pick)
    }
}
