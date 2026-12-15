package io.github.nakulov.strata.sample.palette

import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.picker.createPickerContract
import io.github.nakulov.strata.sample.picker.createPickerScreens

const val OPEN_PICKER_TEXT = "Выбрать цвет"
const val PICK_GREEN_TEXT = "Выбрать: зелёный"
const val CLEAR_TEXT = "Сбросить"
const val GREEN_SELECTED_TEXT = "Выбран цвет: зелёный"
const val NOTHING_SELECTED_TEXT = "Выбран цвет: нет"
const val PICKER_GREEN_TITLE_TEXT = "Выбор цвета · сейчас: зелёный"
const val PICKER_NOTHING_TITLE_TEXT = "Выбор цвета · сейчас: нет"

fun makePaletteWithPickerScreens(): Set<ScreenFactory<*>> {
    return createPaletteScreens(createPickerContract()) + createPickerScreens()
}
