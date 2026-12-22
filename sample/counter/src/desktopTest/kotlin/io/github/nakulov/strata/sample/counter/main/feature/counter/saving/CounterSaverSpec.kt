package io.github.nakulov.strata.sample.counter.main.feature.counter.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.counter.main.feature.counter.CREATED_ENTRY
import io.github.nakulov.strata.sample.counter.main.feature.counter.model.CounterState
import io.kotest.core.spec.style.BehaviorSpec

class CounterSaverSpec : BehaviorSpec({
    val saver = CounterSaver()

    shouldReturnTest(
        expected = CounterSaved(count = 2),
        options = TestOptions(name = "save отдаёт счёт без журнала"),
    ) {
        saver.save(CounterState(count = 2, visibilityLog = listOf(CREATED_ENTRY)))
    }

    shouldReturnTest(
        expected = CounterState(count = 3, visibilityLog = emptyList()),
        options = TestOptions(name = "restore берёт сохранённый счёт"),
    ) {
        saver.restore(
            initial = CounterState(count = 0, visibilityLog = emptyList()),
            saved = CounterSaved(count = 3),
        )
    }

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы счёт.
    withJson {
        shouldDecodeTest(resource = COUNTER_SAVED_RESOURCE, expected = CounterSaved(count = 3))
        shouldEncodeTest(value = CounterSaved(count = 3), resource = COUNTER_SAVED_RESOURCE)
    }
})
