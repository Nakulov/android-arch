package io.github.nakulov.strata.sample.picker.main.feature.picker

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerState

// Пример без загрузки: Effect — само действие.
internal class PickerActor : Actor<PickerAction, PickerState, PickerAction>() {

    init {
        handle<PickerAction.Pick>(PassThroughHandler())
        handle<PickerAction.Clear>(PassThroughHandler())
    }
}
