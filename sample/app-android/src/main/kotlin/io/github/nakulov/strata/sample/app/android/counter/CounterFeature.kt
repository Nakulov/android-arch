package io.github.nakulov.strata.sample.app.android.counter

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction

class CounterFeature : Feature<CounterAction, CounterState, CounterAction, CounterNews>(
    initialState = CounterState(count = 0, visibilityLog = emptyList()),
    actor = CounterActor(),
    reducer = CounterReducer,
    postProcessor = { state, effect ->
        when (effect) {
            is CounterAction.Save -> listOf(Reaction.Out(CounterNews.Saved(count = state.count)))
            is CounterAction.OpenPicker -> listOf(Reaction.Out(CounterNews.OpenPicker))
            else -> emptyList()
        }
    },
    saver = CounterSaver(),
)
