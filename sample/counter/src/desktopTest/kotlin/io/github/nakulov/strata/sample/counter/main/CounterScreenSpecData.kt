package io.github.nakulov.strata.sample.counter.main

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.SavedCountNotice

const val INCREMENT_TEXT = "Плюс один"
const val SAVE_TEXT = "Показать тост"
const val OPEN_PICKER_TEXT = "Выбрать в диалоге"
const val PICKER_TITLE_TEXT = "Выбор"
const val COUNT_ONE_TEXT = "Счёт: 1"
const val COUNT_PICKED_TEXT = "Счёт: 42"

internal fun makeCounterWithPickerScreens(notice: SavedCountNotice): Screens {
    val picker = CounterPickerContract { _ -> CounterPickerTestRoute }
    return Screens(
        setOf(
            screen<CounterRoute> { _ ->
                val counterScreen = remember { CounterScreen(picker, notice) }
                counterScreen.Content()
            },
            screen<CounterPickerTestRoute, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
                BasicText(text = PICKER_TITLE_TEXT)
            },
        ),
    )
}
