package io.github.nakulov.strata.sample.sheet.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class SheetResultSpec : BehaviorSpec({
    given(name = "результат с числом 2") {
        `when` {
            val result = SheetResult(count = 2)
            then {
                result.count shouldBe 2
            }
        }
    }

    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "sheet/result.json", expected = SheetResult(count = 2))
        shouldEncodeTest(value = SheetResult(count = 2), resource = "sheet/result.json")
    }
})
