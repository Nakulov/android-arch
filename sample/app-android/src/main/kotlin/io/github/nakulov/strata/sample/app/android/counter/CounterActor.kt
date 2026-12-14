package io.github.nakulov.strata.sample.app.android.counter

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие.
class CounterActor : Actor<CounterAction, CounterState, CounterAction>() {

    init {
        on<CounterAction.Increment>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<CounterAction.Pick>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<CounterAction.Record>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<CounterAction.Save>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<CounterAction.OpenPicker>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
