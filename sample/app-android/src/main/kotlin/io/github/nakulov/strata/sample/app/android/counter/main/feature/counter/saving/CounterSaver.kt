package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterState
import kotlinx.serialization.serializer

// Журнал видимости не сохраняется: после убийства процесса виден только счёт.
internal class CounterSaver : Saver<CounterState, CounterSaved>(serializer<CounterSaved>()) {

    override fun save(state: CounterState): CounterSaved {
        return CounterSaved(count = state.count)
    }

    override fun restore(initial: CounterState, saved: CounterSaved): CounterState {
        return initial.copy(count = saved.count)
    }
}
