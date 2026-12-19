package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface CounterAction : Action {

    data object Increment : CounterAction, Wish

    data class Pick(
        val count: Int,
    ) : CounterAction,
        Wish

    data class Record(
        val entry: String,
    ) : CounterAction,
        Wish

    data object Save : CounterAction, Wish

    data object OpenPicker : CounterAction, Wish
}
