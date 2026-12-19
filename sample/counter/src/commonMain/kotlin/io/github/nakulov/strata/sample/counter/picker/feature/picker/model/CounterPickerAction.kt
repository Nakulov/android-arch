package io.github.nakulov.strata.sample.counter.picker.feature.picker.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface CounterPickerAction : Action {

    data object Pick : CounterPickerAction, Wish
}
