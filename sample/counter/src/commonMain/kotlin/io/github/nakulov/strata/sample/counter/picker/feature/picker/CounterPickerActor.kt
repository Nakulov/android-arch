package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие.
internal class CounterPickerActor : Actor<CounterPickerAction, CounterPickerState, CounterPickerAction>() {

    init {
        on<CounterPickerAction.Pick>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
