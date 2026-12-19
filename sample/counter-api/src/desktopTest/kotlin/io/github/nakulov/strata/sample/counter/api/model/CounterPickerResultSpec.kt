package io.github.nakulov.strata.sample.counter.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class CounterPickerResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "counter/picked.json", expected = CounterPickerResult(id = 42L))
        shouldEncodeTest(value = CounterPickerResult(id = 42L), resource = "counter/picked.json")
    }
})
