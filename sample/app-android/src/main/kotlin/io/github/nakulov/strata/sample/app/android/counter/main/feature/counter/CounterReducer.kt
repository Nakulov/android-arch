package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter

import io.github.nakulov.strata.core.Reducer
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterState

internal object CounterReducer : Reducer<CounterState, CounterAction> {

    override fun reduce(state: CounterState, effect: CounterAction): CounterState {
        return when (effect) {
            is CounterAction.Increment -> state.copy(count = state.count + 1)
            is CounterAction.Pick -> state.copy(count = effect.count)
            is CounterAction.Record -> state.copy(visibilityLog = state.visibilityLog + effect.entry)
            is CounterAction.Save -> state
            is CounterAction.OpenPicker -> state
        }
    }
}
