package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterState
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие.
internal class CounterActor : Actor<CounterAction, CounterState, CounterAction>() {

    init {
        passThrough<CounterAction.Increment>()
        passThrough<CounterAction.Pick>()
        passThrough<CounterAction.Record>()
        passThrough<CounterAction.Save>()
        passThrough<CounterAction.OpenPicker>()
    }

    private inline fun <reified A : CounterAction> passThrough() {
        on<A>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
