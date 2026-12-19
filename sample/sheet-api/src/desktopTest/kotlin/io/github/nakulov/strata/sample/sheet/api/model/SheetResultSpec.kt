package io.github.nakulov.strata.sample.sheet.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class SheetResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "sheet/result.json", expected = SheetResult(count = 2))
        shouldEncodeTest(value = SheetResult(count = 2), resource = "sheet/result.json")
    }
})
