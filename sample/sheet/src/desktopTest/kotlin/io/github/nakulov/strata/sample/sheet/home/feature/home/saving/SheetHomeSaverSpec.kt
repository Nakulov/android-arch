package io.github.nakulov.strata.sample.sheet.home.feature.home.saving

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
import io.kotest.core.spec.style.BehaviorSpec

class SheetHomeSaverSpec : BehaviorSpec({
    val saver = SheetHomeSaver()

    withGivens(
        nameFn = { case -> "состояние ${case.arg1}" },
        case(arg1 = SheetHomeState(count = 1), arg2 = SheetHomeSaved(count = 1)),
        case(arg1 = SheetHomeState(count = null), arg2 = SheetHomeSaved(count = null)),
    ) { state, saved ->
        shouldReturnTest(expected = saved) {
            saver.save(state)
        }
        shouldReturnTest(expected = state) {
            saver.restore(initial = SheetHomeState(), saved = saved)
        }
    }

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы результат sheet.
    withJson {
        shouldDecodeTest(resource = SHEET_HOME_SAVED_RESOURCE, expected = SheetHomeSaved(count = 1))
        shouldEncodeTest(value = SheetHomeSaved(count = 1), resource = SHEET_HOME_SAVED_RESOURCE)
    }
})
