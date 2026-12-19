package io.github.nakulov.strata.sample.windows.main.feature.windows.saving

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.sample.windows.INPUT_HINT_TEXT
import io.github.nakulov.strata.sample.windows.TYPED_TEXT
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import io.kotest.core.spec.style.BehaviorSpec

class WindowsSaverSpec : BehaviorSpec({
    val saver = WindowsSaver()

    shouldReturnTest(expected = WindowsSaved(text = TYPED_TEXT)) {
        saver.save(WindowsState(text = TYPED_TEXT))
    }

    // Пустая строка — обычное значение: подсказка вместо неё не возвращается.
    withGivens(
        nameFn = { case -> "сохранён текст «${case.arg1}»" },
        case(arg1 = TYPED_TEXT, arg2 = WindowsState(text = TYPED_TEXT)),
        case(arg1 = "", arg2 = WindowsState(text = "")),
    ) { savedText, expected ->
        shouldReturnTest(expected) {
            saver.restore(initial = WindowsState(text = INPUT_HINT_TEXT), saved = WindowsSaved(text = savedText))
        }
    }
})
