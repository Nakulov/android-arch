package io.github.nakulov.strata.sample.counter.main.feature.counter

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterAction
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterState
import io.github.nakulov.strata.sample.counter.main.feature.counter.saving.CounterSaver
import io.github.nakulov.strata.sample.counter.main.router.CounterNavigation
import io.github.nakulov.strata.sample.counter.main.view.model.CounterEvent
import io.github.nakulov.strata.screen.news.ScreenNews

internal class CounterFeature :
    Feature<CounterAction, CounterState, CounterAction, ScreenNews>(
        initialState = CounterState(count = 0, visibilityLog = emptyList()),
        actor = CounterActor(),
        reducer = CounterReducer,
        preProcessor = createReactions {
            on<CounterAction.OpenPicker> { _, _ -> out(CounterNavigation.OpenPicker) }
        },
        postProcessor = createReactions {
            on<CounterAction.Save> { _, state -> out(CounterEvent.Saved(count = state.count)) }
        },
        saver = CounterSaver(),
    )
