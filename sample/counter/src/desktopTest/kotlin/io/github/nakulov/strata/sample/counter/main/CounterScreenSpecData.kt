package io.github.nakulov.strata.sample.counter.main

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.SavedCountNotice
import io.github.nakulov.strata.sample.counter.picker.CounterPickerScreen
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRoute

const val INCREMENT_TEXT = "Плюс один"
const val SAVE_TEXT = "Показать тост"
const val OPEN_PICKER_TEXT = "Выбрать в диалоге"
const val PICKER_TITLE_TEXT = "Выбор"
const val PICK_TEXT = "Выбрать 42"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val COUNT_PICKED_TEXT = "Счёт: 42"

internal fun makeCounterWithPickerScreens(notice: SavedCountNotice): Screens {
    val picker = CounterPickerContract { _ -> CounterPickerRoute }
    return Screens(
        setOf(
            screen<CounterRoute> { _ ->
                val counterScreen = remember { CounterScreen(picker, notice) }
                counterScreen.Content()
            },
            screen<CounterPickerRoute, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
                val pickerScreen = remember { CounterPickerScreen() }
                pickerScreen.Content()
            },
        ),
    )
}
