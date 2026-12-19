package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model.CounterState
import io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.saving.CounterSaver
import io.github.nakulov.strata.sample.app.android.counter.main.router.CounterNavigation
import io.github.nakulov.strata.sample.app.android.counter.main.view.model.CounterEvent

// News — Any: навигация и событие View — разные типы, общий маркер News появится в #144.
internal class CounterFeature :
    Feature<CounterAction, CounterState, CounterAction, Any>(
        initialState = CounterState(count = 0, visibilityLog = emptyList()),
        actor = CounterActor(),
        reducer = CounterReducer,
        postProcessor = { state, effect ->
            when (effect) {
                is CounterAction.Save -> listOf(Reaction.Out(news = CounterEvent.Saved(count = state.count)))
                is CounterAction.OpenPicker -> listOf(Reaction.Out(news = CounterNavigation.OpenPicker))
                else -> emptyList()
            }
        },
        saver = CounterSaver(),
    )
