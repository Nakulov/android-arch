package io.github.nakulov.strata.sample.counter.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class CounterPickerResultSpec : BehaviorSpec({
    given(name = "результат с числом 2") {
        `when` {
            val result = CounterPickerResult(id = 2L)
            then {
                result.id shouldBe 2L
            }
        }
    }

    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "counter/picked.json", expected = CounterPickerResult(id = 42L))
        shouldEncodeTest(value = CounterPickerResult(id = 42L), resource = "counter/picked.json")
    }
})
