package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState

// Демо без загрузки: Effect — само действие.
internal class CounterPickerActor : Actor<CounterPickerAction, CounterPickerState, CounterPickerAction>() {

    init {
        handle<CounterPickerAction.Pick>(PassThroughHandler())
    }
}
