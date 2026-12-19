package io.github.nakulov.strata.sample.counter.picker.feature.picker

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerAction
import io.github.nakulov.strata.sample.counter.picker.feature.picker.model.CounterPickerState
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerNavigation

private const val PICKED_ID = 42L

// Фича выбора: предлагает одно число; выбор — News в Router. О том, что экран показан диалогом, фича не знает.
internal class CounterPickerFeature :
    Feature<CounterPickerAction, CounterPickerState, CounterPickerAction, CounterPickerNavigation>(
        initialState = CounterPickerState(id = PICKED_ID),
        actor = CounterPickerActor(),
        reducer = { state, _ -> state },
        postProcessor = { state, effect ->
            when (effect) {
                is CounterPickerAction.Pick -> listOf(Reaction.Out(CounterPickerNavigation.Picked(id = state.id)))
            }
        },
    )
