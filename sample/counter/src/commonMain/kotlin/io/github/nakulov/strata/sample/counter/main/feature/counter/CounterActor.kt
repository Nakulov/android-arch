package io.github.nakulov.strata.sample.counter.main.feature.counter

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterState

// Демо без загрузки: Effect — само действие.
internal class CounterActor : Actor<CounterAction, CounterState, CounterAction>() {

    init {
        handle<CounterAction.Increment>(PassThroughHandler())
        handle<CounterAction.Pick>(PassThroughHandler())
        handle<CounterAction.Record>(PassThroughHandler())
        handle<CounterAction.Save>(PassThroughHandler())
        handle<CounterAction.OpenPicker>(PassThroughHandler())
    }
}
