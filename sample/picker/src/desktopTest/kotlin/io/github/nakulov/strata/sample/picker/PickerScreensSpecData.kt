package io.github.nakulov.strata.sample.picker

import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen

const val OPEN_PICKER_TEXT = "Открыть выбор"
const val TAKE_RESULT_TEXT = "Забрать результат"
const val SELECTED_COLOR = "красный"
const val SELECTED_TITLE_TEXT = "Выбор цвета · сейчас: красный"
const val PICK_GREEN_TEXT = "Выбрать: зелёный"
const val CLEAR_TEXT = "Сбросить"
const val PICKED_RESULT_TEXT = "Результат: Picked(color=зелёный)"
const val CLEARED_RESULT_TEXT = "Результат: Cleared"

fun makePickerHostScreens(): Set<ScreenFactory<*>> {
    return createPickerScreens() + screen<PickerHostTestRoute> { _ -> PickerHostTestScreen() }
}
