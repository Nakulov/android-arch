package io.github.nakulov.strata.sample.picker.main.feature.picker

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerState
import io.github.nakulov.strata.sample.picker.main.router.PickerNavigation

private val COLORS = listOf("красный", "зелёный")

// Фича выбора: предлагает цвета; выбор и сброс — News в Router. О результате контракта и диалоге фича не знает.
internal class PickerFeature(
    selected: String?,
) : Feature<PickerAction, PickerState, PickerAction, PickerNavigation>(
    initialState = PickerState(colors = COLORS, selected = selected),
    actor = PickerActor(),
    reducer = { state, _ -> state },
    postProcessor = createReactions {
        on<PickerAction.Pick> { pick, _ -> out(PickerNavigation.Picked(color = pick.color)) }
        on<PickerAction.Clear> { _, _ -> out(PickerNavigation.Cleared) }
    },
)
