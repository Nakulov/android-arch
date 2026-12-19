package io.github.nakulov.strata.sample.picker.main.feature.picker.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface PickerAction : Action {

    data class Pick(
        val color: String,
    ) : PickerAction,
        Wish

    data object Clear : PickerAction, Wish
}
