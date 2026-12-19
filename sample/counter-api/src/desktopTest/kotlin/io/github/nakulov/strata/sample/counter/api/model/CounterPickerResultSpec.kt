package io.github.nakulov.strata.sample.counter.api.model

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class CounterPickerResultSpec : BehaviorSpec({
    shouldReturnTest(expected = 2L, options = TestOptions(name = "id результата с числом 2")) {
        CounterPickerResult(id = 2L).id
    }

    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "counter/picked.json", expected = CounterPickerResult(id = 42L))
        shouldEncodeTest(value = CounterPickerResult(id = 42L), resource = "counter/picked.json")
    }
})
